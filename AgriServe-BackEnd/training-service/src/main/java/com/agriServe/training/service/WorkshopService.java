package com.agriServe.training.service;

import com.agriServe.training.dto.request.WorkshopRequest;
import com.agriServe.training.dto.response.OfficerWorkshopSummaryDto;
import com.agriServe.training.dto.response.WorkshopResponse;
import com.agriServe.training.dto.response.WorkshopSummary;
import com.agriServe.training.entity.Workshop;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WorkshopService {

    WorkshopResponse createWorkshop(Long programId, WorkshopRequest request);

    WorkshopResponse getWorkshopById(Long programId, Long workshopId);

    Page<WorkshopResponse> getWorkshopsByProgram(Long programId, Pageable pageable);

    WorkshopResponse updateWorkshop(Long programId, Long workshopId, WorkshopRequest request);

    WorkshopResponse updateWorkshopStatus(Long programId, Long workshopId, Workshop.WorkshopStatus status);

    void deleteWorkshop(Long programId, Long workshopId);

    // Internal
    WorkshopSummary getWorkshopSummary(Long workshopId);

    java.util.List<WorkshopResponse> getWorkshopsByProgram(Long programId);

    java.util.List<Long> getProgramIdsWithWorkshopsCompletedOn(java.time.LocalDate date);

    OfficerWorkshopSummaryDto getOfficerWorkshopSummary(Long officerId);

    // Internal — for Report Service (all workshops across all programs)
    java.util.List<WorkshopResponse> getAllWorkshopsInternal();

    // Internal — for Metrics Service (mark workshops as metrics-calculated)
    void markWorkshopsMetricsCalculated(java.util.List<Long> workshopIds);

    // Internal — get distinct program IDs with uncalculated completed workshops
    java.util.List<Long> getProgramIdsWithUncalculatedWorkshops();
}
