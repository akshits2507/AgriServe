package com.agriServe.training.controller;

import com.agriServe.training.dto.request.WorkshopRequest;
import com.agriServe.training.dto.response.ApiResponse;
import com.agriServe.training.dto.response.WorkshopResponse;
import com.agriServe.training.entity.Workshop;
import com.agriServe.training.service.WorkshopService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/training/programs/{programId}/workshops")
@RequiredArgsConstructor
@Slf4j
public class WorkshopController {

    private final WorkshopService workshopService;

    /**
     * POST /api/v1/training/programs/{programId}/workshops
     * MANAGER only — create a workshop under a program and assign an officer.
     */
    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<WorkshopResponse>> createWorkshop(
            @PathVariable Long programId,
            @Valid @RequestBody WorkshopRequest request) {
        WorkshopResponse response = workshopService.createWorkshop(programId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Workshop created successfully"));
    }

    /**
     * GET /api/v1/training/programs/{programId}/workshops
     * All authenticated users.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'OFFICER', 'FARMER', 'ADMIN', 'AUDITOR', 'COMPLIANCE')")
    public ResponseEntity<ApiResponse<Page<WorkshopResponse>>> getWorkshopsByProgram(
            @PathVariable Long programId,
            @PageableDefault(size = 20, sort = "date") Pageable pageable) {
        Page<WorkshopResponse> page = workshopService.getWorkshopsByProgram(programId, pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    /**
     * GET /api/v1/training/programs/{programId}/workshops/{workshopId}
     * All authenticated users.
     */
    @GetMapping("/{workshopId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'OFFICER', 'FARMER', 'ADMIN', 'AUDITOR', 'COMPLIANCE')")
    public ResponseEntity<ApiResponse<WorkshopResponse>> getWorkshopById(
            @PathVariable Long programId,
            @PathVariable Long workshopId) {
        return ResponseEntity.ok(ApiResponse.success(workshopService.getWorkshopById(programId, workshopId)));
    }

    /**
     * PUT /api/v1/training/programs/{programId}/workshops/{workshopId}
     * MANAGER only — full update of workshop details.
     */
    @PutMapping("/{workshopId}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<WorkshopResponse>> updateWorkshop(
            @PathVariable Long programId,
            @PathVariable Long workshopId,
            @Valid @RequestBody WorkshopRequest request) {
        WorkshopResponse response = workshopService.updateWorkshop(programId, workshopId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Workshop updated successfully"));
    }

    /**
     * PATCH /api/v1/training/programs/{programId}/workshops/{workshopId}/status
     * OFFICER or MANAGER — update only workshop status.
     * Officer marks COMPLETED after marking attendance.
     * Triggers WORKSHOP_FEEDBACK notifications to all ATTENDED farmers if status → COMPLETED.
     */
    @PatchMapping("/{workshopId}/status")
    @PreAuthorize("hasAnyRole('OFFICER', 'MANAGER')")
    public ResponseEntity<ApiResponse<WorkshopResponse>> updateWorkshopStatus(
            @PathVariable Long programId,
            @PathVariable Long workshopId,
            @RequestParam Workshop.WorkshopStatus status) {
        WorkshopResponse response = workshopService.updateWorkshopStatus(programId, workshopId, status);
        return ResponseEntity.ok(ApiResponse.success(response, "Workshop status updated successfully"));
    }

    /**
     * DELETE /api/v1/training/programs/{programId}/workshops/{workshopId}
     * ADMIN only.
     */
    @DeleteMapping("/{workshopId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteWorkshop(
            @PathVariable Long programId,
            @PathVariable Long workshopId) {
        workshopService.deleteWorkshop(programId, workshopId);
        return ResponseEntity.ok(ApiResponse.success(null, "Workshop deleted successfully"));
    }
}
