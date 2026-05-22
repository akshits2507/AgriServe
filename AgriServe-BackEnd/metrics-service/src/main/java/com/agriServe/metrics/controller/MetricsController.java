package com.agriServe.metrics.controller;

import com.agriServe.metrics.dto.ApiResponse;
import com.agriServe.metrics.dto.OfficerMetricResponse;
import com.agriServe.metrics.dto.ProgramMetricResponse;
import com.agriServe.metrics.service.MetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Read-only REST controller for Metrics Service.
 * Accessible by MANAGER, ADMIN, and AUDITOR roles.
 * No write endpoints are exposed — metrics are computed exclusively by the scheduler.
 */
@Slf4j
@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
public class MetricsController {

    private final MetricsService metricsService;

    // ─────────────────────────────────────────────────────────────────────────
    // Program Metrics
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * GET /api/v1/metrics/programs?page=0&size=20&sort=programId,asc
     * Returns a paginated list of all computed program metrics.
     */
    @GetMapping("/programs")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN', 'AUDITOR')")
    public ResponseEntity<ApiResponse<Page<ProgramMetricResponse>>> getAllProgramMetrics(
            @PageableDefault(size = 20, sort = "programId") Pageable pageable) {

        log.debug("GET /api/metrics/programs page={} size={}",
                pageable.getPageNumber(), pageable.getPageSize());

        Page<ProgramMetricResponse> page = metricsService.getAllProgramMetrics(pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    /**
     * GET /api/v1/metrics/programs/{programId}
     * Returns the metric record for a specific program.
     */
    @GetMapping("/programs/{programId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN', 'AUDITOR')")
    public ResponseEntity<ApiResponse<ProgramMetricResponse>> getProgramMetric(
            @PathVariable Long programId) {

        log.debug("GET /api/metrics/programs/{}", programId);
        ProgramMetricResponse response = metricsService.getProgramMetric(programId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * POST /api/metrics/compute/programs/{programId}
     * Use when the manager needs metrics for a completed program.
     */
    @PostMapping("/compute/programs/{programId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> triggerProgramMetricsForProgram(
            @PathVariable Long programId) {
        log.info("[Manual] Program metrics computation triggered for programId={}", programId);
        metricsService.computeProgramMetric(programId);
        return ResponseEntity.ok(ApiResponse.success(null,
                "Program metrics computed for programId=" + programId));
    }


    // ─────────────────────────────────────────────────────────────────────────
    // Officer Metrics
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * GET /api/metrics/officers
     * Returns a paginated list of all computed officer metrics.
     */
    @GetMapping("/officers")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN', 'AUDITOR')")
    public ResponseEntity<ApiResponse<Page<OfficerMetricResponse>>> getAllOfficerMetrics(
            @PageableDefault(size = 20, sort = "officerId") Pageable pageable) {

        log.debug("GET /api/metrics/officers page={} size={}",
                pageable.getPageNumber(), pageable.getPageSize());
        Page<OfficerMetricResponse> page = metricsService.getAllOfficerMetrics(pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    @GetMapping("/officers/{officerId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN', 'AUDITOR')")
    public ResponseEntity<ApiResponse<OfficerMetricResponse>> getOfficerMetric(
            @PathVariable Long officerId) {

        log.debug("GET /api/metrics/officers/{}", officerId);
        OfficerMetricResponse response = metricsService.getOfficerMetric(officerId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * POST /api/metrics/compute/officers/{officerId}
     * Force-recomputes metrics for a specific officer.
     */
    @PostMapping("/compute/officers/{officerId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> triggerOfficerMetricsForOfficer(
            @PathVariable Long officerId) {
        log.info("[Manual] Officer metrics computation triggered for officerId={}", officerId);
        metricsService.computeOfficerMetric(officerId);
        return ResponseEntity.ok(ApiResponse.success(null,
                "Officer metrics computed for officerId=" + officerId));
    }
}
