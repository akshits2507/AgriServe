package com.agriServe.training.service;

import com.agriServe.training.dto.request.ParticipationRequest;
import com.agriServe.training.dto.response.ParticipationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ParticipationService {

    /**
     * Register a farmer (identified by farmerId from JWT) for a workshop.
     * Enforces unique (workshopId, farmerId) — 409 on duplicate.
     */
    ParticipationResponse registerFarmer(Long workshopId, Long farmerIdFromJwt);

    ParticipationResponse getParticipationById(Long workshopId, Long participationId);

    Page<ParticipationResponse> getParticipantsByWorkshop(Long workshopId, Pageable pageable);

    Page<ParticipationResponse> getParticipationsByFarmer(Long workshopId, Long farmerId, Pageable pageable);

    /**
     * Update attendance status — OFFICER only.
     */
    ParticipationResponse updateAttendanceStatus(Long workshopId, Long participationId, ParticipationRequest request, Long userId);

    void deleteParticipation(Long workshopId, Long participationId, Long userId);

    // Internal — for Metrics Service
    long countDistinctParticipantsByProgram(Long programId);

    // Internal — for Report Service (farmer inactivity detection)
    java.util.List<ParticipationResponse> getAllParticipationsInternal();
}
