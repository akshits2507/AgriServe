package com.agriServe.advisoryservice.service.impl;

import com.agriServe.advisoryservice.client.AuditLogClient;
import com.agriServe.advisoryservice.client.FarmerServiceClient;
import com.agriServe.advisoryservice.client.NotificationServiceClient;
import com.agriServe.advisoryservice.dto.AdvisorySessionRequest;
import com.agriServe.advisoryservice.dto.AdvisorySessionResponse;
import com.agriServe.advisoryservice.dto.OfficerSessionSummaryDto;
import com.agriServe.advisoryservice.entity.AdvisoryContent;
import com.agriServe.advisoryservice.entity.AdvisoryRequest;
import com.agriServe.advisoryservice.entity.AdvisorySession;
import com.agriServe.advisoryservice.entity.RequestStatus;
import com.agriServe.advisoryservice.entity.SessionStatus;
import com.agriServe.advisoryservice.exception.AccessDeniedException;
import com.agriServe.advisoryservice.exception.ConflictException;
import com.agriServe.advisoryservice.exception.ResourceNotFoundException;
import com.agriServe.advisoryservice.exception.ValidationException;
import com.agriServe.advisoryservice.mapper.AdvisorySessionMapper;
import com.agriServe.advisoryservice.repository.AdvisoryContentRepository;
import com.agriServe.advisoryservice.repository.AdvisoryRequestRepository;
import com.agriServe.advisoryservice.repository.AdvisorySessionRepository;
import com.agriServe.advisoryservice.repository.SessionFeedbackRepository;
import com.agriServe.advisoryservice.service.AdvisorySessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdvisorySessionServiceImpl implements AdvisorySessionService {

    private final AdvisorySessionRepository sessionRepository;
    private final AdvisoryContentRepository contentRepository;
    private final SessionFeedbackRepository feedbackRepository;
    private final AdvisorySessionMapper sessionMapper;
    private final NotificationServiceClient notificationClient;
    private final AdvisoryRequestRepository advisoryRequestRepository;
    private final AuditLogClient auditLogClient;
    private final FarmerServiceClient farmerServiceClient;

    @Override
    @Transactional
    public AdvisorySessionResponse createSession(AdvisorySessionRequest request, Long officerId) {
        log.info("Creating advisory session for requestID: {} by officerId: {}", request.getRequestId(), officerId);

        // Business Rule: 1:1 — no session may already exist for this requestId
        // Exception: if the existing session is RESCHEDULED, allow creating a new one
        if (sessionRepository.existsByRequestId(request.getRequestId())) {
            sessionRepository.findByRequestId(request.getRequestId()).ifPresent(existing -> {
                if (existing.getStatus() != SessionStatus.RESCHEDULED) {
                    throw new ConflictException(
                            "An advisory session already exists for request ID: " + request.getRequestId());
                }
            });
        }

        // Validate AdvisoryRequest exists
        AdvisoryRequest advisoryRequest = advisoryRequestRepository.findById(request.getRequestId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Advisory request not found with ID: " + request.getRequestId()));

        // Validate request is in a state that can have a session created
        if (advisoryRequest.getStatus() == RequestStatus.RESOLVED
                || advisoryRequest.getStatus() == RequestStatus.CANCELLED) {
            throw new ValidationException(
                "Cannot create a session for a " + advisoryRequest.getStatus() + " advisory request. " +
                "Only PENDING or IN_PROGRESS requests can have sessions created.");
        }

        // Validate no session collision for the officer within a 1-hour window
        LocalDateTime windowStart = request.getSessionDate().minusHours(1);
        LocalDateTime windowEnd = request.getSessionDate().plusHours(1);
        if (sessionRepository.existsOfficerSessionInWindow(officerId, windowStart, windowEnd)) {
            throw new ConflictException(
                "Officer ID: " + officerId +
                " already has a session scheduled within 1 hour of " + request.getSessionDate() + ".");
        }

        AdvisorySession session = sessionMapper.toEntity(request);
        // Set officerId from JWT, not from request body
        session.setOfficerId(officerId);
        // Override farmerId from the AdvisoryRequest entity — never trust the request body
        session.setFarmerId(advisoryRequest.getFarmerId());

        // Resolve optional contentId → AdvisoryContent entity
        if (request.getContentId() != null) {
            AdvisoryContent content = contentRepository.findById(request.getContentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Advisory content not found with ID: " + request.getContentId()));
            session.setContent(content);
        }

        session.setStatus(SessionStatus.SCHEDULED);
        AdvisorySession saved = sessionRepository.save(session);
        log.info("Advisory session created with ID: {}", saved.getSessionId());
        auditLogClient.log(officerId, "SESSION_CREATED",
                "AdvisorySession/" + saved.getSessionId(),
                "requestId=" + request.getRequestId() + ", officerId=" + officerId);

        // Auto-update linked AdvisoryRequest to IN_PROGRESS
        if (advisoryRequest.getStatus() != RequestStatus.IN_PROGRESS) {
            advisoryRequest.setStatus(RequestStatus.IN_PROGRESS);
            advisoryRequestRepository.save(advisoryRequest);
            log.info("[AUDIT] ADVISORY_REQUEST_AUTO_IN_PROGRESS requestId={} via sessionId={}",
                    advisoryRequest.getRequestId(), saved.getSessionId());
        }

        // Notify farmer — SESSION_SCHEDULED
        notificationClient.sendSessionScheduledNotification(saved.getFarmerId(), saved.getSessionId(), saved.getSessionDate());

        return sessionMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AdvisorySessionResponse getSessionById(Long sessionId, Long userIdFromJwt, String role) {
        AdvisorySession session = findSessionOrThrow(sessionId);
        if ("FARMER".equals(role)) {
            Long callerFarmerId = farmerServiceClient.getFarmerIdByUserId(userIdFromJwt);
            enforceFarmerSelfAccess(role, callerFarmerId, session.getFarmerId(),
                    "FARMER can only view their own advisory sessions.");
        }
        return sessionMapper.toResponse(session);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdvisorySessionResponse> getAllSessions(SessionStatus status, Pageable pageable) {
        Page<AdvisorySession> page = (status != null)
                ? sessionRepository.findByStatus(status, pageable)
                : sessionRepository.findAll(pageable);
        return page.map(sessionMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdvisorySessionResponse> getSessionsByFarmer(Long farmerId, Long userIdFromJwt,
                                                              String role, Pageable pageable) {
        if ("FARMER".equals(role)) {
            Long callerFarmerId = farmerServiceClient.getFarmerIdByUserId(userIdFromJwt);
            enforceFarmerSelfAccess(role, callerFarmerId, farmerId,
                    "FARMER can only view their own advisory sessions.");
        }
        return sessionRepository.findByFarmerId(farmerId, pageable)
                .map(sessionMapper::toResponse);
    }

    @Override
    @Transactional
    public AdvisorySessionResponse updateSessionStatus(Long sessionId, SessionStatus newStatus) {
        log.info("Updating session ID: {} to status: {}", sessionId, newStatus);
        AdvisorySession session = findSessionOrThrow(sessionId);
        session.setStatus(newStatus);
        AdvisorySession updated = sessionRepository.save(session);
        log.info("Session ID: {} status updated to: {}", sessionId, newStatus);
        auditLogClient.log(session.getOfficerId(), "SESSION_STATUS_UPDATED",
                "AdvisorySession/" + sessionId,
                "newStatus=" + newStatus);

        if (newStatus == SessionStatus.COMPLETED) {
            // Auto-resolve the linked AdvisoryRequest
            advisoryRequestRepository.findById(session.getRequestId()).ifPresent(linkedRequest -> {
                if (linkedRequest.getStatus() != RequestStatus.RESOLVED) {
                    linkedRequest.setStatus(RequestStatus.RESOLVED);
                    advisoryRequestRepository.save(linkedRequest);
                    log.info("[AUDIT] ADVISORY_REQUEST_AUTO_RESOLVED requestId={} via sessionId={}",
                            linkedRequest.getRequestId(), sessionId);
                }
            });
            notificationClient.sendSessionFeedbackNotification(
                    updated.getFarmerId(), updated.getSessionId());
        }
        // When RESCHEDULED — keep the linked request as IN_PROGRESS (not resolved)

        return sessionMapper.toResponse(updated);
    }

    // ─── Internal endpoints ───────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public AdvisorySessionResponse getSessionByIdInternal(Long sessionId) {
        return sessionMapper.toResponse(findSessionOrThrow(sessionId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdvisorySessionResponse> getAllSessionsInternal() {
        return sessionRepository.findAllSessions()
                .stream()
                .map(sessionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public OfficerSessionSummaryDto getOfficerSessionSummary(Long officerId) {
        Long sessionCount = sessionRepository.countByOfficerId(officerId);
        Double avgRating = feedbackRepository.findAverageRatingByOfficerId(officerId);
        return OfficerSessionSummaryDto.builder()
                .officerId(officerId)
                .totalSessions(sessionCount != null ? sessionCount : 0L)
                .avgRating(avgRating != null ? avgRating : 0.0)
                .build();
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private AdvisorySession findSessionOrThrow(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Advisory session not found with ID: " + sessionId));
    }

    private void enforceFarmerSelfAccess(String role, Long callerFarmerId,
                                          Long resourceFarmerId, String errorMsg) {
        if ("FARMER".equals(role) && !callerFarmerId.equals(resourceFarmerId)) {
            throw new AccessDeniedException(errorMsg);
        }
    }
}
