package com.agriServe.advisoryservice.service.impl;

import com.agriServe.advisoryservice.client.AuditLogClient;
import com.agriServe.advisoryservice.client.FarmerServiceClient;
import com.agriServe.advisoryservice.dto.SessionFeedbackRequest;
import com.agriServe.advisoryservice.dto.SessionFeedbackResponse;
import com.agriServe.advisoryservice.entity.AdvisorySession;
import com.agriServe.advisoryservice.entity.SessionFeedback;
import com.agriServe.advisoryservice.entity.SessionStatus;
import com.agriServe.advisoryservice.exception.AccessDeniedException;
import com.agriServe.advisoryservice.exception.ConflictException;
import com.agriServe.advisoryservice.exception.ResourceNotFoundException;
import com.agriServe.advisoryservice.exception.ValidationException;
import com.agriServe.advisoryservice.mapper.SessionFeedbackMapper;
import com.agriServe.advisoryservice.repository.AdvisorySessionRepository;
import com.agriServe.advisoryservice.repository.SessionFeedbackRepository;
import com.agriServe.advisoryservice.service.SessionFeedbackService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SessionFeedbackServiceImpl implements SessionFeedbackService {

    private final SessionFeedbackRepository feedbackRepository;
    private final AdvisorySessionRepository sessionRepository;
    private final SessionFeedbackMapper feedbackMapper;
    private final AuditLogClient auditLogClient;
    private final FarmerServiceClient farmerServiceClient;

    @Override
    @Transactional
    public SessionFeedbackResponse submitFeedback(Long sessionId,
                                                   SessionFeedbackRequest request,
                                                   Long farmerIdFromJwt) {
        log.info("Submitting feedback for session ID: {} by farmer ID: {}", sessionId, farmerIdFromJwt);

        // 1. Fetch the session
        AdvisorySession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Advisory session not found with ID: " + sessionId));

        // 2. Resolve actual farmerId from userId, then validate ownership
        Long farmerId = farmerServiceClient.getFarmerIdByUserId(farmerIdFromJwt);
        if (!session.getFarmerId().equals(farmerId)) {
            throw new AccessDeniedException(
                    "FARMER can only submit feedback for their own advisory sessions.");
        }

        // 3. Validate session is COMPLETED
        if (session.getStatus() != SessionStatus.COMPLETED) {
            throw new ValidationException(
                    "Feedback can only be submitted for COMPLETED sessions. " +
                    "Current status: " + session.getStatus());
        }

        // 4. Unique constraint check — avoid DB-level duplicate key error with a clear 409
        if (feedbackRepository.existsBySessionIdAndFarmerId(sessionId, farmerId)) {
            throw new ConflictException(
                    "Feedback already submitted for session ID: " + sessionId +
                    " by farmer ID: " + farmerId);
        }

        // 5. Build and save
        SessionFeedback feedback = feedbackMapper.toEntity(request);
        feedback.setSessionId(sessionId);
        feedback.setFarmerId(farmerId);

        SessionFeedback saved = feedbackRepository.save(feedback);
        log.info("Session feedback saved with ID: {}", saved.getFeedbackId());
        auditLogClient.log(farmerIdFromJwt, "SESSION_FEEDBACK_SUBMITTED",
                "SessionFeedback/" + saved.getFeedbackId(),
                "sessionId=" + sessionId + ", rating=" + request.getRating());
        return feedbackMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SessionFeedbackResponse getFeedbackById(Long sessionId, Long feedbackId,
                                                   Long userIdFromJwt, String role) {
        SessionFeedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Feedback not found with ID: " + feedbackId));
        if (!feedback.getSessionId().equals(sessionId)) {
            throw new ResourceNotFoundException(
                    "Feedback id=" + feedbackId + " does not belong to session id=" + sessionId);
        }

        // FARMER can only access their own feedback.
        if (role != null && "FARMER".equalsIgnoreCase(role)) {
            Long callerFarmerId = farmerServiceClient.getFarmerIdByUserId(userIdFromJwt);
            if (!callerFarmerId.equals(feedback.getFarmerId())) {
                throw new AccessDeniedException("FARMER can only view their own feedback.");
            }
        }

        return feedbackMapper.toResponse(feedback);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SessionFeedbackResponse> getFeedbackBySession(Long sessionId, Pageable pageable) {
        // Validate session exists
        if (!sessionRepository.existsById(sessionId)) {
            throw new ResourceNotFoundException("Advisory session not found with ID: " + sessionId);
        }
        return feedbackRepository.findBySessionId(sessionId, pageable)
                .map(feedbackMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SessionFeedbackResponse> getFeedbackByFarmer(Long farmerId, Long farmerIdFromJwt,
                                                              String role, Pageable pageable) {
        if ("FARMER".equals(role)) {
            Long callerFarmerId = farmerServiceClient.getFarmerIdByUserId(farmerIdFromJwt);
            if (!callerFarmerId.equals(farmerId)) {
                throw new AccessDeniedException("FARMER can only view their own feedback.");
            }
        }
        return feedbackRepository.findByFarmerId(farmerId, pageable)
                .map(feedbackMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getFeedbackSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("overallAverageRating", feedbackRepository.findOverallAverageRating());
        summary.put("totalFeedbackCount", feedbackRepository.count());
        return summary;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionFeedbackResponse> getAllFeedbackInternal() {
        return feedbackRepository.findAll().stream()
                .map(feedbackMapper::toResponse)
                .collect(Collectors.toList());
    }
}
