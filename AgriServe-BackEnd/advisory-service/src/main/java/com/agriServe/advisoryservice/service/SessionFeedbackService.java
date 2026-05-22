package com.agriServe.advisoryservice.service;

import com.agriServe.advisoryservice.dto.SessionFeedbackRequest;
import com.agriServe.advisoryservice.dto.SessionFeedbackResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface SessionFeedbackService {

    SessionFeedbackResponse submitFeedback(Long sessionId, SessionFeedbackRequest request,
                                           Long farmerIdFromJwt);

    SessionFeedbackResponse getFeedbackById(Long sessionId, Long feedbackId,
                                            Long userIdFromJwt, String role);

    Page<SessionFeedbackResponse> getFeedbackBySession(Long sessionId, Pageable pageable);

    Page<SessionFeedbackResponse> getFeedbackByFarmer(Long farmerId, Long farmerIdFromJwt,
                                                       String role, Pageable pageable);

    // Internal — used by Report Service
    Map<String, Object> getFeedbackSummary();

    // Internal — returns all feedback records for report generation
    List<SessionFeedbackResponse> getAllFeedbackInternal();
}
