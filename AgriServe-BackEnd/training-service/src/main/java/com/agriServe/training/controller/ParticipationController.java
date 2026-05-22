package com.agriServe.training.controller;

import com.agriServe.training.client.FarmerServiceClient;
import com.agriServe.training.config.AgriServePrincipal;
import com.agriServe.training.dto.request.ParticipationRequest;
import com.agriServe.training.dto.response.ApiResponse;
import com.agriServe.training.dto.response.ParticipationResponse;
import com.agriServe.training.exception.ForbiddenAccessException;
import com.agriServe.training.service.ParticipationService;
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
@RequestMapping("/api/training/workshops/{workshopId}/participants")
@RequiredArgsConstructor
@Slf4j
public class ParticipationController {

    private final ParticipationService participationService;
    private final FarmerServiceClient farmerServiceClient;

    /**
     * POST /api/v1/training/workshops/{workshopId}/participants
     * FARMER only — registers themselves using userId from JWT.
     * farmerId is NEVER taken from request body; always from JWT claims.
     */
    @PostMapping
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse<ParticipationResponse>> registerForWorkshop(
            @PathVariable Long workshopId,
            @AuthenticationPrincipal AgriServePrincipal principal) {

        Long farmerIdFromJwt = principal.getUserId();
        ParticipationResponse response = participationService.registerFarmer(workshopId, farmerIdFromJwt);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Successfully registered for workshop"));
    }

    /**
     * GET /api/v1/training/workshops/{workshopId}/participants
     * OFFICER, MANAGER, ADMIN, AUDITOR, COMPLIANCE can list all participants.
     * FARMER can only see their own — self-access enforced in service via farmerId filter.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('OFFICER', 'MANAGER', 'ADMIN', 'AUDITOR', 'COMPLIANCE')")
    public ResponseEntity<ApiResponse<Page<ParticipationResponse>>> getParticipantsByWorkshop(
            @PathVariable Long workshopId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ParticipationResponse> page = participationService.getParticipantsByWorkshop(workshopId, pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    /**
     * GET /api/v1/training/workshops/{workshopId}/participants/{participationId}
     * FARMER: only their own record. Others: any record.
     */
    @GetMapping("/{participationId}")
    @PreAuthorize("hasAnyRole('FARMER', 'OFFICER', 'MANAGER', 'ADMIN', 'AUDITOR', 'COMPLIANCE')")
    public ResponseEntity<ApiResponse<ParticipationResponse>> getParticipationById(
            @PathVariable Long workshopId,
            @PathVariable Long participationId,
            @AuthenticationPrincipal AgriServePrincipal principal) {

        ParticipationResponse response = participationService.getParticipationById(workshopId, participationId);

        // FARMER self-access: resolve actual farmerId from userId then compare
        if ("FARMER".equals(principal.getRole())) {
            Long farmerId = farmerServiceClient.getFarmerIdByUserId(principal.getUserId());
            if (!response.getFarmerId().equals(farmerId)) {
                throw new ForbiddenAccessException("You can only view your own participation records");
            }
        }

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * PUT /api/v1/training/workshops/{workshopId}/participants/{participationId}
     * OFFICER only — update attendance status.
     */
    @PutMapping("/{participationId}")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<ApiResponse<ParticipationResponse>> updateAttendanceStatus(
            @PathVariable Long workshopId,
            @PathVariable Long participationId,
            @RequestBody ParticipationRequest request,
            @AuthenticationPrincipal AgriServePrincipal principal) {

        ParticipationResponse response = participationService.updateAttendanceStatus(workshopId, participationId, request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Attendance status updated successfully"));
    }

    /**
     * GET /api/v1/training/workshops/{workshopId}/participants/my
     * FARMER — convenience endpoint to view their own participation for a workshop.
     */
    @GetMapping("/my")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse<Page<ParticipationResponse>>> getMyParticipations(
            @PathVariable Long workshopId,
            @AuthenticationPrincipal AgriServePrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {

        Long farmerId = farmerServiceClient.getFarmerIdByUserId(principal.getUserId());
        Page<ParticipationResponse> page = participationService
                .getParticipationsByFarmer(workshopId, farmerId, pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    /**
     * DELETE /api/v1/training/workshops/{workshopId}/participants/{participationId}
     * ADMIN only.
     */
    @DeleteMapping("/{participationId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteParticipation(
            @PathVariable Long workshopId,
            @PathVariable Long participationId,
            @AuthenticationPrincipal AgriServePrincipal principal) {
        participationService.deleteParticipation(workshopId, participationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Participation record deleted successfully"));
    }
}
