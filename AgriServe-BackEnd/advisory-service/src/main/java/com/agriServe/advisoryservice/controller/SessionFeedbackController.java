package com.agriServe.advisoryservice.controller;

import com.agriServe.advisoryservice.dto.ApiResponse;
import com.agriServe.advisoryservice.dto.SessionFeedbackRequest;
import com.agriServe.advisoryservice.dto.SessionFeedbackResponse;
import com.agriServe.advisoryservice.service.SessionFeedbackService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/advisory/sessions/{sessionId}/feedback")
@RequiredArgsConstructor
@Slf4j
public class SessionFeedbackController {

    private final SessionFeedbackService feedbackService;
    /**
     * POST /api/v1/advisory/sessions/{sessionId}/feedback
     * FARMER only — submits feedback for their own COMPLETED session.
     * farmerID is extracted from JWT, not the request body.
     * Returns 409 if feedback already exists for this (sessionId, farmerId).
     * Returns 400 if session is not COMPLETED.
     * Returns 403 if session does not belong to this farmer.
     */
    @PostMapping
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse<SessionFeedbackResponse>> submitFeedback(
            @PathVariable Long sessionId,
            @Valid @RequestBody SessionFeedbackRequest request,
            HttpServletRequest httpRequest) {

        Long farmerIdFromJwt = (Long) httpRequest.getAttribute("userId");
        SessionFeedbackResponse response = feedbackService.submitFeedback(sessionId, request, farmerIdFromJwt);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Feedback submitted successfully."));
    }

    /**
     * GET /api/v1/advisory/sessions/{sessionId}/feedback
     * FARMER can view feedback for their own session; officers/managers/etc can view any.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('FARMER','OFFICER','MANAGER','ADMIN','COMPLIANCE','AUDITOR')")
    public ResponseEntity<ApiResponse<Page<SessionFeedbackResponse>>> getFeedbackBySession(
            @PathVariable Long sessionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdDate,desc") String sort) {

        Pageable pageable = buildPageable(page, size, sort);
        Page<SessionFeedbackResponse> result = feedbackService.getFeedbackBySession(sessionId, pageable);
        return ResponseEntity.ok(ApiResponse.success(result, "Feedback for session retrieved."));
    }

    /**
     * GET /api/v1/advisory/sessions/{sessionId}/feedback/{feedbackId}
     * All authenticated roles — view a specific feedback record.
     */
    @GetMapping("/{feedbackId}")
    @PreAuthorize("hasAnyRole('FARMER','OFFICER','MANAGER','ADMIN','COMPLIANCE','AUDITOR')")
    public ResponseEntity<ApiResponse<SessionFeedbackResponse>> getFeedbackById(
            @PathVariable Long sessionId,
            @PathVariable Long feedbackId,
            HttpServletRequest httpRequest) {

        Long userIdFromJwt = (Long) httpRequest.getAttribute("userId");
        String role = (String) httpRequest.getAttribute("role");
        SessionFeedbackResponse response = feedbackService.getFeedbackById(sessionId, feedbackId, userIdFromJwt, role);
        return ResponseEntity.ok(ApiResponse.success(response, "Feedback retrieved."));
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private Pageable buildPageable(int page, int size, String sort) {
        String[] sortParts = sort.split(",");
        Sort.Direction direction = sortParts.length > 1 && "asc".equalsIgnoreCase(sortParts[1])
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(page, size, Sort.by(direction, sortParts[0]));
    }
}
