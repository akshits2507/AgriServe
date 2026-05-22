package com.agriServe.advisoryservice.service.impl;

import com.agriServe.advisoryservice.client.AuditLogClient;
import com.agriServe.advisoryservice.client.FarmerServiceClient;
import com.agriServe.advisoryservice.dto.AdvisoryRequestDTO;
import com.agriServe.advisoryservice.dto.AdvisoryRequestResponse;
import com.agriServe.advisoryservice.entity.AdvisoryRequest;
import com.agriServe.advisoryservice.entity.RequestStatus;
import com.agriServe.advisoryservice.entity.SessionStatus;
import com.agriServe.advisoryservice.exception.AccessDeniedException;
import com.agriServe.advisoryservice.exception.ConflictException;
import com.agriServe.advisoryservice.exception.ResourceNotFoundException;
import com.agriServe.advisoryservice.exception.ValidationException;
import com.agriServe.advisoryservice.mapper.AdvisoryRequestMapper;
import com.agriServe.advisoryservice.repository.AdvisoryRequestRepository;
import com.agriServe.advisoryservice.repository.AdvisorySessionRepository;
import com.agriServe.advisoryservice.service.AdvisoryRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdvisoryRequestServiceImpl implements AdvisoryRequestService {

    private final AdvisoryRequestRepository requestRepository;
    private final AdvisoryRequestMapper requestMapper;
    private final AuditLogClient auditLogClient;
    private final AdvisorySessionRepository sessionRepository;
    private final FarmerServiceClient farmerServiceClient;

    @Override
    @Transactional
    public AdvisoryRequestResponse createRequest(AdvisoryRequestDTO dto, Long userId) {

        log.info("Creating advisory request for userId: {}", userId);
        AdvisoryRequest entity = requestMapper.toEntity(dto);

        // Resolve actual farmerId (farmer table PK) from userId (identity service PK)
        Long farmerId = farmerServiceClient.getFarmerIdByUserId(userId);
        entity.setFarmerId(farmerId);
        entity.setStatus(RequestStatus.PENDING);

        AdvisoryRequest saved = requestRepository.save(entity);
        log.info("Advisory request created with ID: {}", saved.getRequestId());
        auditLogClient.log(userId, "ADVISORY_REQUEST_CREATED",
                "AdvisoryRequest/" + saved.getRequestId(),
                "userId=" + userId + ", topic=" + saved.getTopic());

        return requestMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AdvisoryRequestResponse getRequestById(Long requestId, Long userId, String role) {
        AdvisoryRequest request = findRequestOrThrow(requestId);
        if ("FARMER".equals(role)) {
            Long farmerId = farmerServiceClient.getFarmerIdByUserId(userId);
            enforcefarmerSelfAccess(role, farmerId, request.getFarmerId(),
                    "FARMER can only view their own advisory requests.");
        }
        return requestMapper.toResponse(request);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdvisoryRequestResponse> getAllRequests(RequestStatus status, Pageable pageable) {
        Page<AdvisoryRequest> page = (status != null)
                ? requestRepository.findByStatus(status, pageable)
                : requestRepository.findAll(pageable);
        return page.map(requestMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdvisoryRequestResponse> getRequestsByFarmer(Long farmerId, Long userId,
                                                              String role, Pageable pageable) {
        if ("FARMER".equals(role)) {
            Long callerFarmerId = farmerServiceClient.getFarmerIdByUserId(userId);
            enforcefarmerSelfAccess(role, callerFarmerId, farmerId,
                    "FARMER can only view their own advisory requests.");
        }
        return requestRepository.findByFarmerId(farmerId, pageable)
                .map(requestMapper::toResponse);
    }

    @Override
    @Transactional
    public AdvisoryRequestResponse cancelRequest(Long requestId, Long cancelledByUserId) {
        AdvisoryRequest request = findRequestOrThrow(requestId);

        if (request.getStatus() == RequestStatus.RESOLVED) {
            throw new ValidationException("Cannot cancel a RESOLVED advisory request.");
        }
        if (request.getStatus() == RequestStatus.CANCELLED) {
            throw new ConflictException("Advisory request is already CANCELLED.");
        }

        sessionRepository.findByRequestId(requestId).ifPresent(session -> {
            if (session.getStatus() != SessionStatus.COMPLETED &&
                    session.getStatus() != SessionStatus.CANCELLED) {
                session.setStatus(SessionStatus.CANCELLED);
                sessionRepository.save(session);
                log.info("[AUDIT] SESSION_AUTO_CANCELLED sessionId={} due to request cancellation",
                        session.getSessionId());
            }
        });

        request.setStatus(RequestStatus.CANCELLED);
        AdvisoryRequest saved = requestRepository.save(request);
        log.info("[AUDIT] ADVISORY_REQUEST_CANCELLED requestId={} by userId={}",
                requestId, cancelledByUserId);
        auditLogClient.log(cancelledByUserId, "ADVISORY_REQUEST_CANCELLED",
                "AdvisoryRequest/" + requestId,
                "cancelledBy=" + cancelledByUserId);
        return requestMapper.toResponse(saved);
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private AdvisoryRequest findRequestOrThrow(Long requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Advisory request not found with ID: " + requestId));
    }

    /**
     * If caller is FARMER, their farmerID must match the resource owner's farmerID.
     * Officers, Managers, Admins, Compliance, and Auditors bypass this check.
     */
    private void enforcefarmerSelfAccess(String role, Long callerFarmerId,
                                          Long resourceFarmerId, String errorMsg) {
        if ("FARMER".equals(role) && !callerFarmerId.equals(resourceFarmerId)) {
            throw new AccessDeniedException(errorMsg);
        }
    }
}
