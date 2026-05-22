package com.agriServe.training.service;

import com.agriServe.training.dto.request.WorkshopFeedbackRequest;
import com.agriServe.training.dto.response.WorkshopFeedbackResponse;
import com.agriServe.training.dto.response.WorkshopFeedbackSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WorkshopFeedbackService {

    /**
     * Submit feedback for a workshop.
     * farmerIdFromJwt is extracted from JWT — not from request body.
     * Enforces all business rules:
     *   - Participation record must exist for (workshopId, farmerId)
     *   - Participation.AttendanceStatus must be ATTENDED
     *   - Workshop.Status must be COMPLETED
     *   - Unique (workshopId, farmerId) — 409 on duplicate
     */
    WorkshopFeedbackResponse submitFeedback(Long workshopId, WorkshopFeedbackRequest request, Long farmerIdFromJwt);

    WorkshopFeedbackResponse getFeedbackById(Long workshopId, Long feedbackId);

    Page<WorkshopFeedbackResponse> getFeedbackByWorkshop(Long workshopId, Pageable pageable);

    Page<WorkshopFeedbackResponse> getFeedbackByFarmer(Long workshopId, Long farmerId, Pageable pageable);

    // Internal — for Metrics Service
    WorkshopFeedbackSummary getFeedbackSummary(Long workshopId);

    // Internal — for Report Service (all feedback records)
    java.util.List<WorkshopFeedbackResponse> getAllFeedbackInternal();
}
