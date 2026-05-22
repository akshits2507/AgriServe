package com.agriServe.metrics.service.impl;

import com.agriServe.metrics.client.AdvisoryServiceClient;
import com.agriServe.metrics.client.IdentityServiceClient;
import com.agriServe.metrics.client.TrainingServiceClient;
import com.agriServe.metrics.dto.*;
import com.agriServe.metrics.entity.OfficerMetric;
import com.agriServe.metrics.entity.ProgramMetric;
import com.agriServe.metrics.exception.ResourceNotFoundException;
import com.agriServe.metrics.mapper.MetricsMapper;
import com.agriServe.metrics.repository.OfficerMetricRepository;
import com.agriServe.metrics.repository.ProgramMetricRepository;
import com.agriServe.metrics.service.MetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MetricsServiceImpl implements MetricsService {

    private final ProgramMetricRepository programMetricRepository;
    private final OfficerMetricRepository officerMetricRepository;
    private final TrainingServiceClient trainingClient;
    private final AdvisoryServiceClient advisoryClient;
    private final IdentityServiceClient identityClient;
    private final MetricsMapper metricsMapper;

    // ─────────────────────────────────────────────────────────────────────────
    // Program Metrics Computation
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void computeProgramMetric(Long programId) {
        log.info("[ProgramMetrics] Triggered for programId={}", programId);
        try {
            // Force-recompute from ALL completed workshops regardless of metricsCalculated flag
            processProgramFull(programId);
        } catch (Exception ex) {
            log.error("[ProgramMetrics] Error computing metric for programId={}: {}",
                    programId, ex.getMessage(), ex);
        }
    }

    /**
     * Force-recomputes metrics for a program from ALL completed workshops.
     * Used when the manager manually triggers generation for a COMPLETED program.
     */
    private void processProgramFull(Long programId) {
        List<WorkshopDto> workshops = trainingClient.getWorkshopsByProgram(programId);

        List<WorkshopDto> completedWorkshops = workshops.stream()
                .filter(w -> "COMPLETED".equals(w.getStatus()))
                .toList();

        if (completedWorkshops.isEmpty()) {
            log.debug("[ProgramMetrics] No completed workshops for programId={}", programId);
            // Still upsert a zeroed metric so the manager sees the record exists
        }

        computeAndSaveProgramMetric(programId, workshops, completedWorkshops);
    }

    private void computeAndSaveProgramMetric(Long programId,
                                              List<WorkshopDto> allWorkshops,
                                              List<WorkshopDto> targetWorkshops) {
        BigDecimal ratingSum = BigDecimal.ZERO;
        int feedbackCount = 0;
        //List<Long> targetWorkshopIds = new java.util.ArrayList<>();

        for (WorkshopDto workshop : targetWorkshops) {
            WorkshopFeedbackSummaryDto summary =
                    trainingClient.getWorkshopFeedbackSummary(workshop.getWorkshopId());
            if (summary.getAvgRating() != null && summary.getFeedbackCount() != null
                    && summary.getFeedbackCount() > 0) {
                ratingSum = ratingSum.add(
                        summary.getAvgRating().multiply(
                                BigDecimal.valueOf(summary.getFeedbackCount())));
                feedbackCount += summary.getFeedbackCount();
            }
        }

        ProgramMetric metric = programMetricRepository.findByProgramId(programId)
                .orElse(ProgramMetric.builder()
                        .programId(programId)
                        .totalRatingSum(BigDecimal.ZERO)
                        .totalFeedbackCount(0)
                        .completedWorkshopCount(0)
                        .totalParticipants(0)
                        .build());

        BigDecimal mergedRatingSum;
        int mergedFeedbackCount;

            // Replace totals entirely when doing a full recompute
            mergedRatingSum = ratingSum;
            mergedFeedbackCount = feedbackCount;

        BigDecimal avgWorkshopRating = mergedFeedbackCount > 0
                ? mergedRatingSum.divide(BigDecimal.valueOf(mergedFeedbackCount), 2, RoundingMode.HALF_UP)
                : null;

        long allCompletedCount = allWorkshops.stream()
                .filter(w -> "COMPLETED".equals(w.getStatus()))
                .count();

        ParticipantCountDto countDto = trainingClient.getParticipantCount(programId);
        int totalParticipants = countDto.getTotalParticipants() != null
                ? countDto.getTotalParticipants() : 0;

        metric.setTotalRatingSum(mergedRatingSum);
        metric.setTotalFeedbackCount(mergedFeedbackCount);
        metric.setAvgWorkshopRating(avgWorkshopRating);
        metric.setTotalParticipants(totalParticipants);
        metric.setCompletedWorkshopCount((int) allCompletedCount);
        metric.setLastCalculatedDate(LocalDate.now());

        programMetricRepository.save(metric);
        log.debug("[ProgramMetrics] Upserted metric for programId={} | avgRating={} | participants={} | completedWorkshops={}",
                programId, avgWorkshopRating, totalParticipants, allCompletedCount);

    }

    // ─────────────────────────────────────────────────────────────────────────
    // Officer Metrics Computation
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void computeOfficerMetric(Long officerId) {
        log.info("[OfficerMetrics] Triggered for officerId={}", officerId);
        try {
            UserDto officer = new UserDto();
            officer.setUserId(officerId);
            processOfficer(officer);
        } catch (Exception ex) {
            log.error("[OfficerMetrics] Error computing metric for officerId={}: {}",
                    officerId, ex.getMessage(), ex);
        }
    }

    private int processOfficer(UserDto officer) {
        Long officerId = officer.getUserId();

        OfficerSessionSummaryDto sessionSummary = advisoryClient.getOfficerSessionSummary(officerId);
        OfficerWorkshopSummaryDto workshopSummary = trainingClient.getOfficerWorkshopSummary(officerId);

        OfficerMetric metric = officerMetricRepository.findByOfficerId(officerId)
                .orElse(OfficerMetric.builder().officerId(officerId).build());

        metric.setAvgSessionRating(sessionSummary.getAvgRating() != null
                ? BigDecimal.valueOf(sessionSummary.getAvgRating()) : null);
        metric.setTotalSessions(sessionSummary.getTotalSessions() != null
                ? sessionSummary.getTotalSessions().intValue() : 0);
        metric.setAvgWorkshopRating(workshopSummary.getAvgRating());
        metric.setTotalWorkshops(workshopSummary.getTotalWorkshops() != null
                ? workshopSummary.getTotalWorkshops() : 0);
        metric.setLastCalculatedDate(LocalDate.now());

        officerMetricRepository.save(metric);
        log.debug("[OfficerMetrics] Upserted metric for officerId={} | sessions={} avgSessionRating={} | workshops={} avgWorkshopRating={}",
                officerId, metric.getTotalSessions(), metric.getAvgSessionRating(),
                metric.getTotalWorkshops(), metric.getAvgWorkshopRating());
        return 1;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Read-only access
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<ProgramMetricResponse> getAllProgramMetrics(Pageable pageable) {
        return programMetricRepository.findAll(pageable)
                .map(metricsMapper::toProgramMetricResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ProgramMetricResponse getProgramMetric(Long programId) {
        ProgramMetric metric = programMetricRepository.findByProgramId(programId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No metrics found for programId: " + programId));
        return metricsMapper.toProgramMetricResponse(metric);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OfficerMetricResponse> getAllOfficerMetrics(Pageable pageable) {
        return officerMetricRepository.findAll(pageable)
                .map(metricsMapper::toOfficerMetricResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public OfficerMetricResponse getOfficerMetric(Long officerId) {
        OfficerMetric metric = officerMetricRepository.findByOfficerId(officerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No metrics found for officerId: " + officerId));
        return metricsMapper.toOfficerMetricResponse(metric);
    }
}
