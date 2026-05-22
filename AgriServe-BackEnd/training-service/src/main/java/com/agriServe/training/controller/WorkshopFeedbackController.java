package com.agriServe.training.controller;

import com.agriServe.training.client.FarmerServiceClient;
import com.agriServe.training.config.AgriServePrincipal;
import com.agriServe.training.dto.request.WorkshopFeedbackRequest;
import com.agriServe.training.dto.response.ApiResponse;
import com.agriServe.training.dto.response.WorkshopFeedbackResponse;
import com.agriServe.training.exception.ForbiddenAccessException;
import com.agriServe.training.service.WorkshopFeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/training/workshops/{workshopId}/feedback")
@RequiredArgsConstructor
@Slf4j
public class WorkshopFeedbackController {

    private final WorkshopFeedbackService feedbackService;
    private final FarmerServiceClient farmerServiceClient;

    /**
     * POST /api/v1/training/workshops/{workshopId}/feedback
     * FARMER only — submit feedback for a workshop they attended.
     * farmerId is extracted from JWT; never accepted from request body.
     * All business validations are enforced in the service layer.
     */
    @PostMapping
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse<WorkshopFeedbackResponse>> submitFeedback(
            @PathVariable Long workshopId,
            @Valid @RequestBody WorkshopFeedbackRequest request,
            @AuthenticationPrincipal AgriServePrincipal principal) {

        Long farmerIdFromJwt = principal.getUserId();
        WorkshopFeedbackResponse response = feedbackService.submitFeedback(workshopId, request, farmerIdFromJwt);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Feedback submitted successfully"));
    }

    /**
     * GET /api/v1/training/workshops/{workshopId}/feedback
     * OFFICER, MANAGER, ADMIN, AUDITOR, COMPLIANCE — view all feedback for a workshop.
     * FARMER: use /my endpoint for their own feedback.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('OFFICER', 'MANAGER', 'ADMIN', 'AUDITOR', 'COMPLIANCE')")
    public ResponseEntity<ApiResponse<Page<WorkshopFeedbackResponse>>> getFeedbackByWorkshop(
            @PathVariable Long workshopId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<WorkshopFeedbackResponse> page = feedbackService.getFeedbackByWorkshop(workshopId, pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    /**
     * GET /api/v1/training/workshops/{workshopId}/feedback/{feedbackId}
     * FARMER: only their own. Others: any.
     */
    @GetMapping("/{feedbackId}")
    @PreAuthorize("hasAnyRole('FARMER', 'OFFICER', 'MANAGER', 'ADMIN', 'AUDITOR', 'COMPLIANCE')")
    public ResponseEntity<ApiResponse<WorkshopFeedbackResponse>> getFeedbackById(
            @PathVariable Long workshopId,
            @PathVariable Long feedbackId,
            @AuthenticationPrincipal AgriServePrincipal principal) {

        WorkshopFeedbackResponse response = feedbackService.getFeedbackById(workshopId, feedbackId);

        // FARMER self-access: resolve actual farmerId from userId then compare
        if ("FARMER".equals(principal.getRole())) {
            Long farmerId = farmerServiceClient.getFarmerIdByUserId(principal.getUserId());
            if (!response.getFarmerId().equals(farmerId)) {
                throw new ForbiddenAccessException("You can only view your own feedback records");
            }
        }

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * GET /api/v1/training/workshops/{workshopId}/feedback/my
     * FARMER — view their own feedback for this workshop.
     */
    @GetMapping("/my")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse<Page<WorkshopFeedbackResponse>>> getMyFeedback(
            @PathVariable Long workshopId,
            @AuthenticationPrincipal AgriServePrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {

        Long farmerId = farmerServiceClient.getFarmerIdByUserId(principal.getUserId());
        Page<WorkshopFeedbackResponse> page = feedbackService.getFeedbackByFarmer(workshopId, farmerId, pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }
}
