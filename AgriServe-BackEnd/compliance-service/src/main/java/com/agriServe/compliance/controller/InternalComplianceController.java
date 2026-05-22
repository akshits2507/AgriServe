package com.agriServe.compliance.controller;

import com.agriServe.compliance.dto.response.ApiResponse;
import com.agriServe.compliance.dto.response.AuditResponse;
import com.agriServe.compliance.dto.response.ComplianceRecordResponse;
import com.agriServe.compliance.service.AuditService;
import com.agriServe.compliance.service.ComplianceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Internal endpoints — no JWT required.
 * Secured at network/API-gateway level, not at application level.
 * Consumed by: Report Service (COMPLIANCE-scoped report generation).
 */
@RestController
@RequestMapping("/api/internal/compliance")
@RequiredArgsConstructor
@Slf4j
public class InternalComplianceController {

    private final ComplianceService complianceService;
    private final AuditService auditService;

    /**
     * GET /api/v1/internal/compliance/records
     * Returns paginated compliance record list for COMPLIANCE-scoped Report generation.
     */
    @GetMapping("/records")
    public ResponseEntity<ApiResponse<Page<ComplianceRecordResponse>>> getAllRecords(
            @PageableDefault(size = 100, sort = "date") Pageable pageable) {
        log.debug("[INTERNAL] getAllComplianceRecords");
        Page<ComplianceRecordResponse> page = complianceService.getAllRecords(pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    /**
     * GET /api/v1/internal/compliance/audits
     * Returns paginated audit list for COMPLIANCE-scoped Report generation.
     */
    @GetMapping("/audits")
    public ResponseEntity<ApiResponse<Page<AuditResponse>>> getAllAudits(
            @PageableDefault(size = 100, sort = "date") Pageable pageable) {
        log.debug("[INTERNAL] getAllAudits");
        Page<AuditResponse> page = auditService.getAllAudits(pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }
}
