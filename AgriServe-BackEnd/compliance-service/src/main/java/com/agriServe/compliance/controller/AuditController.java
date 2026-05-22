package com.agriServe.compliance.controller;

import com.agriServe.compliance.config.AgriServePrincipal;
import com.agriServe.compliance.dto.request.AuditRequest;
import com.agriServe.compliance.dto.request.AuditStatusUpdateRequest;
import com.agriServe.compliance.dto.response.ApiResponse;
import com.agriServe.compliance.dto.response.AuditResponse;
import com.agriServe.compliance.entity.Audit;
import com.agriServe.compliance.service.AuditService;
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
@RequestMapping("/api/compliance/audits")
@RequiredArgsConstructor
@Slf4j
public class AuditController {

    private final AuditService auditService;

    // ── WRITE endpoints — COMPLIANCE only ───────────────────────────────────
    // AUDITOR attempting any write → @PreAuthorize blocks → 403 from GlobalExceptionHandler

    /**
     * POST /api/v1/compliance/audits
     * AUDITOR only — independently reviews a compliance record and records findings.
     * Validates that request.auditorId == JWT principal userId.
     */
    @PostMapping
    @PreAuthorize("hasRole('AUDITOR')")
    public ResponseEntity<ApiResponse<AuditResponse>> createAudit(
            @Valid @RequestBody AuditRequest request,
            @AuthenticationPrincipal AgriServePrincipal principal) {

        AuditResponse response = auditService.createAudit(request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Audit created successfully"));
    }

    /**
     * PUT /api/v1/compliance/audits/{id}/status
     * AUDITOR only — update status (and optionally findings).
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('AUDITOR')")
    public ResponseEntity<ApiResponse<AuditResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody AuditStatusUpdateRequest request) {
        AuditResponse response = auditService.updateStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Audit status updated successfully"));
    }

    /**
     * PUT /api/v1/compliance/audits/{id}
     * AUDITOR only — update full audit record (scope, date, findings).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('AUDITOR')")
    public ResponseEntity<ApiResponse<AuditResponse>> updateAudit(
            @PathVariable Long id,
            @Valid @RequestBody AuditRequest request,
            @AuthenticationPrincipal AgriServePrincipal principal) {
        AuditResponse response = auditService.updateAudit(id, request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Audit updated successfully"));
    }

    /**
     * DELETE /api/v1/compliance/audits/{id}
     * AUDITOR only.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('AUDITOR')")
    public ResponseEntity<ApiResponse<Void>> deleteAudit(@PathVariable Long id) {
        auditService.deleteAudit(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Audit deleted successfully"));
    }

    // ── READ endpoints — AUDITOR, ADMIN only ─────────────────────────

    /**
     * GET /api/v1/compliance/audits
     * AUDITOR, ADMIN. All other roles → 403.
     * Optional filters: ?status=OPEN, ?scope=ADVISORY, ?officerId=5
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('AUDITOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<Page<AuditResponse>>> getAudits(
            @RequestParam(required = false) Audit.AuditStatus status,
            @RequestParam(required = false) Long auditorId,
            @PageableDefault(size = 20, sort = "date") Pageable pageable) {

        Page<AuditResponse> page;

        if (auditorId != null) {
            page = auditService.getAuditsByOfficer(auditorId, pageable);
        } else if (status != null) {
            page = auditService.getAuditsByStatus(status, pageable);
        } else {
            page = auditService.getAllAudits(pageable);
        }

        return ResponseEntity.ok(ApiResponse.success(page));
    }

    /**
     * GET /api/v1/compliance/audits/{id}
     * AUDITOR, ADMIN. All other roles → 403.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('AUDITOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<AuditResponse>> getAuditById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(auditService.getAuditById(id)));
    }
}
