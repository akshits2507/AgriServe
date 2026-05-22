package com.agriServe.metrics.service;

import com.agriServe.metrics.dto.OfficerMetricResponse;
import com.agriServe.metrics.dto.ProgramMetricResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MetricsService {

    // ─── Computation (invoked by scheduler) ───────────────────────────────────

    /** Triggered when a workshop completes — recomputes metric for its program. */
    void computeProgramMetric(Long programId);

    /** Computes/refreshes metric for a single officer. */
    void computeOfficerMetric(Long officerId);

    // ─── Read (exposed via controller) ────────────────────────────────────────

    Page<ProgramMetricResponse> getAllProgramMetrics(Pageable pageable);

    ProgramMetricResponse getProgramMetric(Long programId);

    Page<OfficerMetricResponse> getAllOfficerMetrics(Pageable pageable);

    OfficerMetricResponse getOfficerMetric(Long officerId);
}
