package com.agriServe.compliance.controller;

import com.agriServe.compliance.config.AgriServePrincipal;
import com.agriServe.compliance.dto.request.ComplianceRecordRequest;
import com.agriServe.compliance.dto.request.ComplianceResultUpdateRequest;
import com.agriServe.compliance.dto.response.ApiResponse;
import com.agriServe.compliance.dto.response.ComplianceRecordResponse;
import com.agriServe.compliance.entity.ComplianceRecord;
import com.agriServe.compliance.service.ComplianceService;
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
@RequestMapping("/api/compliance/records")
@RequiredArgsConstructor
@Slf4j
public class ComplianceRecordController {

    private final ComplianceService complianceService;

    // ── WRITE endpoints — COMPLIANCE only ───────────────────────────────────
    // AUDITOR attempting POST/PUT/DELETE will be caught by @PreAuthorize
    // and mapped to 403 by GlobalExceptionHandler.handleAccessDenied()

    /**
     * POST /api/v1/compliance/records
     * COMPLIANCE only. AUDITOR → 403.
     */
    @PostMapping
    @PreAuthorize("hasRole('COMPLIANCE')")
    public ResponseEntity<ApiResponse<ComplianceRecordResponse>> createRecord(
            @Valid @RequestBody ComplianceRecordRequest request,
            @AuthenticationPrincipal AgriServePrincipal principal) {
        ComplianceRecordResponse response = complianceService.createRecord(request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Compliance record created successfully"));
    }

    /**
     * PUT /api/v1/compliance/records/{id}/result
     * COMPLIANCE only. AUDITOR → 403.
     */
    @PutMapping("/{id}/result")
    @PreAuthorize("hasRole('COMPLIANCE')")
    public ResponseEntity<ApiResponse<ComplianceRecordResponse>> updateResult(
            @PathVariable Long id,
            @Valid @RequestBody ComplianceResultUpdateRequest request,
            @AuthenticationPrincipal AgriServePrincipal principal) {
        ComplianceRecordResponse response = complianceService.updateResult(id, request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Compliance record result updated successfully"));
    }

    /**
     * DELETE /api/v1/compliance/records/{id}
     * COMPLIANCE only. AUDITOR → 403.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('COMPLIANCE')")
    public ResponseEntity<ApiResponse<Void>> deleteRecord(
            @PathVariable Long id,
            @AuthenticationPrincipal AgriServePrincipal principal) {
        complianceService.deleteRecord(id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Compliance record deleted successfully"));
    }

    // ── READ endpoints — COMPLIANCE, AUDITOR, ADMIN ─────────────────────────

    /**
     * GET /api/v1/compliance/records
     * COMPLIANCE, AUDITOR, ADMIN. All other roles → 403.
     * Optional query params: ?type=ADVISORY&result=COMPLIANT
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('COMPLIANCE', 'AUDITOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<Page<ComplianceRecordResponse>>> getRecords(
            @RequestParam(required = false) ComplianceRecord.ComplianceType type,
            @RequestParam(required = false) ComplianceRecord.ComplianceResult result,
            @PageableDefault(size = 20, sort = "date") Pageable pageable) {

        Page<ComplianceRecordResponse> page;

        if (type != null && result != null) {
            page = complianceService.getRecordsByTypeAndResult(type, result, pageable);
        } else if (type != null) {
            page = complianceService.getRecordsByType(type, pageable);
        } else if (result != null) {
            page = complianceService.getRecordsByResult(result, pageable);
        } else {
            page = complianceService.getAllRecords(pageable);
        }

        return ResponseEntity.ok(ApiResponse.success(page));
    }

    /**
     * GET /api/v1/compliance/records/{id}
     * COMPLIANCE, AUDITOR, ADMIN. All other roles → 403.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('COMPLIANCE', 'AUDITOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<ComplianceRecordResponse>> getRecordById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(complianceService.getRecordById(id)));
    }
}
