package com.agriServe.advisoryservice.controller;

import com.agriServe.advisoryservice.dto.AdvisorySessionResponse;
import com.agriServe.advisoryservice.dto.ApiResponse;
import com.agriServe.advisoryservice.dto.OfficerSessionSummaryDto;
import com.agriServe.advisoryservice.dto.SessionFeedbackResponse;
import com.agriServe.advisoryservice.service.AdvisorySessionService;
import com.agriServe.advisoryservice.service.SessionFeedbackService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Internal endpoints — no JWT required.
 * Secured at the API Gateway / network level.
 * Consumed by Metrics Service and Report Service only.
 */
@RestController
@RequestMapping("/api/internal/advisory")
@RequiredArgsConstructor
@Slf4j
public class InternalAdvisoryController {

    private final AdvisorySessionService sessionService;
    private final SessionFeedbackService feedbackService;

    /**
     * GET /api/v1/internal/advisory/sessions/{sessionId}
     * Used by Metrics Service to fetch individual session data.
     */
    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<AdvisorySessionResponse>> getSessionById(
            @PathVariable Long sessionId) {
        log.info("[INTERNAL] Fetching session by ID: {}", sessionId);
        AdvisorySessionResponse response = sessionService.getSessionByIdInternal(sessionId);
        return ResponseEntity.ok(ApiResponse.success(response, "Session data retrieved (internal)."));
    }

    /**
     * GET /api/v1/internal/advisory/sessions
     * Used by Report Service for FEEDBACK-scoped reports.
     * Returns all sessions without pagination for report generation.
     */
    @GetMapping("/sessions")
    public ResponseEntity<ApiResponse<List<AdvisorySessionResponse>>> getAllSessions() {
        log.info("[INTERNAL] Fetching all sessions for report service.");
        List<AdvisorySessionResponse> sessions = sessionService.getAllSessionsInternal();
        return ResponseEntity.ok(ApiResponse.success(sessions, "All sessions retrieved (internal)."));
    }

    /**
     * GET /api/internal/advisory/feedback/summary
     * Used by Report Service to build FEEDBACK-scoped report metrics.
     * Returns: { overallAverageRating, totalFeedbackCount }
     */
    @GetMapping("/feedback/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFeedbackSummary() {
        log.info("[INTERNAL] Fetching feedback summary for report service.");
        Map<String, Object> summary = feedbackService.getFeedbackSummary();
        return ResponseEntity.ok(ApiResponse.success(summary, "Feedback summary retrieved (internal)."));
    }

    /**
     * GET /api/internal/advisory/feedback
     * Used by Report Service for FEEDBACK-scoped reports.
     * Returns all feedback records without pagination for report generation.
     */
    @GetMapping("/feedback")
    public ResponseEntity<ApiResponse<List<SessionFeedbackResponse>>> getAllFeedback() {
        log.info("[INTERNAL] Fetching all feedback records for report service.");
        List<SessionFeedbackResponse> feedback = feedbackService.getAllFeedbackInternal();
        return ResponseEntity.ok(ApiResponse.success(feedback, "All feedback retrieved (internal)."));
    }

    @GetMapping("/officers/{officerId}/sessions/summary")
    public ResponseEntity<ApiResponse<OfficerSessionSummaryDto>> getOfficerSessionSummary(
            @PathVariable Long officerId) {
        log.info("[INTERNAL] Fetching officer session summary for officerId: {}", officerId);
        OfficerSessionSummaryDto summary = sessionService.getOfficerSessionSummary(officerId);
        return ResponseEntity.ok(ApiResponse.success(summary, "Officer session summary retrieved."));
    }
}
