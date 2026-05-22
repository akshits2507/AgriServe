package com.agriServe.training.controller;

import com.agriServe.training.dto.response.ApiResponse;
import com.agriServe.training.dto.response.OfficerWorkshopSummaryDto;
import com.agriServe.training.dto.response.TrainingProgramResponse;
import com.agriServe.training.dto.response.WorkshopFeedbackResponse;
import com.agriServe.training.dto.response.WorkshopFeedbackSummary;
import com.agriServe.training.dto.response.WorkshopResponse;
import com.agriServe.training.dto.response.WorkshopSummary;
import com.agriServe.training.dto.response.ParticipationResponse;
import com.agriServe.training.service.ParticipationService;
import com.agriServe.training.service.TrainingProgramService;
import com.agriServe.training.service.WorkshopFeedbackService;
import com.agriServe.training.service.WorkshopService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Internal endpoints — no JWT required.
 * These are secured at the network/API-gateway level.
 * Consumed by: Metrics Service, Report Service.
 */
@RestController
@RequestMapping("/api/internal/training")
@RequiredArgsConstructor
@Slf4j
public class InternalTrainingController {

    private final WorkshopFeedbackService feedbackService;
    private final ParticipationService participationService;
    private final TrainingProgramService programService;
    private final WorkshopService workshopService;

    /**
     * GET /api/v1/internal/training/workshops/{workshopId}/feedback/summary
     * Returns avg rating + feedback count for a workshop.
     * Consumed by: Metrics Service (OfficerMetric calculation).
     */
    @GetMapping("/workshops/{workshopId}/feedback/summary")
    public ResponseEntity<ApiResponse<WorkshopFeedbackSummary>> getWorkshopFeedbackSummary(
            @PathVariable Long workshopId) {
        log.debug("[INTERNAL] getWorkshopFeedbackSummary workshopId={}", workshopId);
        WorkshopFeedbackSummary summary = feedbackService.getFeedbackSummary(workshopId);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    /**
     * GET /api/v1/internal/training/programs/{programId}/participants/count
     * Returns total distinct participants across all workshops in a program.
     * Consumed by: Metrics Service (ProgramMetric calculation).
     */
    @GetMapping("/programs/{programId}/participants/count")
    public ResponseEntity<ApiResponse<Long>> getProgramParticipantCount(
            @PathVariable Long programId) {
        log.debug("[INTERNAL] getProgramParticipantCount programId={}", programId);
        long count = participationService.countDistinctParticipantsByProgram(programId);
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    /**
     * GET /api/v1/internal/training/programs
     * Returns paginated list of all training programs.
     * Consumed by: Report Service (PROGRAM-scoped report generation).
     */
    @GetMapping("/programs")
    public ResponseEntity<ApiResponse<Page<TrainingProgramResponse>>> getAllPrograms(
            @PageableDefault(size = 100) Pageable pageable) {
        log.debug("[INTERNAL] getAllPrograms");
        Page<TrainingProgramResponse> page = programService.getAllPrograms(pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    /**
     * GET /api/v1/internal/training/workshops/{workshopId}/summary
     * Returns a full workshop summary (registration counts, attendance, avg rating).
     * Consumed by: Report Service.
     */
    @GetMapping("/workshops/{workshopId}/summary")
    public ResponseEntity<ApiResponse<WorkshopSummary>> getWorkshopSummary(
            @PathVariable Long workshopId) {
        log.debug("[INTERNAL] getWorkshopSummary workshopId={}", workshopId);
        WorkshopSummary summary = workshopService.getWorkshopSummary(workshopId);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    @GetMapping("/workshops")
    public ResponseEntity<ApiResponse<java.util.List<WorkshopResponse>>> getWorkshopsByProgram(
            @RequestParam Long programId) {
        log.debug("[INTERNAL] getWorkshopsByProgram programId={}", programId);
        java.util.List<WorkshopResponse> workshops = workshopService.getWorkshopsByProgram(programId);
        return ResponseEntity.ok(ApiResponse.success(workshops));
    }

    @GetMapping("/workshops/completed-programs")
    public ResponseEntity<ApiResponse<java.util.List<Long>>> getProgramIdsWithWorkshopsCompletedOn(
            @RequestParam @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate date) {
        log.debug("[INTERNAL] getProgramIdsWithWorkshopsCompletedOn date={}", date);
        java.util.List<Long> programIds = workshopService.getProgramIdsWithWorkshopsCompletedOn(date);
        return ResponseEntity.ok(ApiResponse.success(programIds));
    }

    @GetMapping("/officers/{officerId}/workshops/summary")
    public ResponseEntity<ApiResponse<OfficerWorkshopSummaryDto>> getOfficerWorkshopSummary(
            @PathVariable Long officerId) {
        log.debug("[INTERNAL] getOfficerWorkshopSummary officerId={}", officerId);
        OfficerWorkshopSummaryDto summary = workshopService.getOfficerWorkshopSummary(officerId);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    /**
     * GET /api/internal/training/workshops/all
     * Returns all workshops across all programs without pagination.
     * Consumed by: Report Service (PROGRAM-scoped report).
     */
    @GetMapping("/workshops/all")
    public ResponseEntity<ApiResponse<java.util.List<WorkshopResponse>>> getAllWorkshops() {
        log.debug("[INTERNAL] getAllWorkshops for report service");
        java.util.List<WorkshopResponse> workshops = workshopService.getAllWorkshopsInternal();
        return ResponseEntity.ok(ApiResponse.success(workshops));
    }

    /**
     * GET /api/internal/training/feedback/all
     * Returns all workshop feedback records without pagination.
     * Consumed by: Report Service (FEEDBACK-scoped report).
     */
    @GetMapping("/feedback/all")
    public ResponseEntity<ApiResponse<java.util.List<WorkshopFeedbackResponse>>> getAllWorkshopFeedback() {
        log.debug("[INTERNAL] getAllWorkshopFeedback for report service");
        java.util.List<WorkshopFeedbackResponse> feedback = feedbackService.getAllFeedbackInternal();
        return ResponseEntity.ok(ApiResponse.success(feedback));
    }

    /**
     * GET /api/internal/training/workshops/uncalculated-program-ids
     * Returns distinct program IDs that have COMPLETED workshops with metricsCalculated=false.
     * Consumed by: Metrics Service (daily program metrics scheduler).
     */
    @GetMapping("/workshops/uncalculated-program-ids")
    public ResponseEntity<ApiResponse<java.util.List<Long>>> getProgramIdsWithUncalculatedWorkshops() {
        log.debug("[INTERNAL] getProgramIdsWithUncalculatedWorkshops");
        java.util.List<Long> programIds = workshopService.getProgramIdsWithUncalculatedWorkshops();
        return ResponseEntity.ok(ApiResponse.success(programIds));
    }

    /**
     * PUT /api/internal/training/workshops/mark-metrics-calculated
     * Marks the given workshop IDs as metricsCalculated=true.
     * Consumed by: Metrics Service (after computing program metrics).
     */
    @PutMapping("/workshops/mark-metrics-calculated")
    public ResponseEntity<ApiResponse<Void>> markWorkshopsMetricsCalculated(
            @RequestBody java.util.List<Long> workshopIds) {
        log.debug("[INTERNAL] markWorkshopsMetricsCalculated ids={}", workshopIds);
        workshopService.markWorkshopsMetricsCalculated(workshopIds);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * GET /api/internal/training/participations/all
     * Returns all participations (farmerId + workshopId + createdAt) for farmer inactivity detection.
     * Consumed by: Report Service (FARMER-scoped report).
     */
    @GetMapping("/participations/all")
    public ResponseEntity<ApiResponse<java.util.List<ParticipationResponse>>> getAllParticipations() {
        log.debug("[INTERNAL] getAllParticipations for report service");
        java.util.List<ParticipationResponse> participations = participationService.getAllParticipationsInternal();
        return ResponseEntity.ok(ApiResponse.success(participations));
    }
}
