package com.agriServe.training.service.impl;

import com.agriServe.training.client.AuditLogClient;
import com.agriServe.training.client.FarmerServiceClient;
import com.agriServe.training.dto.request.WorkshopFeedbackRequest;
import com.agriServe.training.dto.response.WorkshopFeedbackResponse;
import com.agriServe.training.dto.response.WorkshopFeedbackSummary;
import com.agriServe.training.entity.Participation;
import com.agriServe.training.entity.Workshop;
import com.agriServe.training.entity.WorkshopFeedback;
import com.agriServe.training.exception.ConflictException;
import com.agriServe.training.exception.ResourceNotFoundException;
import com.agriServe.training.exception.ValidationException;
import com.agriServe.training.mapper.WorkshopFeedbackMapper;
import com.agriServe.training.repository.ParticipationRepository;
import com.agriServe.training.repository.WorkshopFeedbackRepository;
import com.agriServe.training.repository.WorkshopRepository;
import com.agriServe.training.service.WorkshopFeedbackService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkshopFeedbackServiceImpl implements WorkshopFeedbackService {

    private final WorkshopFeedbackRepository feedbackRepository;
    private final WorkshopRepository workshopRepository;
    private final ParticipationRepository participationRepository;
    private final WorkshopFeedbackMapper feedbackMapper;
    private final AuditLogClient auditLogClient;
    private final FarmerServiceClient farmerServiceClient;

    @Override
    @Transactional
    public WorkshopFeedbackResponse submitFeedback(Long workshopId,
                                                    WorkshopFeedbackRequest request,
                                                    Long farmerIdFromJwt) {
        // 1. Resolve workshop
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Workshop", workshopId));

        // 2. Business Rule: Workshop.Status must be COMPLETED
        if (workshop.getStatus() != Workshop.WorkshopStatus.COMPLETED) {
            throw new ValidationException(
                    "Feedback can only be submitted for COMPLETED workshops. " +
                    "Workshop id=" + workshopId + " is currently " + workshop.getStatus());
        }

        // 3. Resolve actual farmerId from userId
        Long farmerId = farmerServiceClient.getFarmerIdByUserId(farmerIdFromJwt);

        // 4. Business Rule: Participation record must exist for (workshopId, farmerId)
        Optional<Participation> participationOpt =
                participationRepository.findByWorkshopIdAndFarmerId(workshopId, farmerId);

        if (participationOpt.isEmpty()) {
            throw new ValidationException(
                    "No participation record found for farmerId=" + farmerId +
                    " in workshopId=" + workshopId + ". You must be registered to submit feedback.");
        }

        // 5. Business Rule: Participation.AttendanceStatus must be ATTENDED
        Participation participation = participationOpt.get();
        if (participation.getAttendanceStatus() != Participation.AttendanceStatus.ATTENDED) {
            throw new ValidationException(
                    "Feedback can only be submitted by farmers who ATTENDED the workshop. " +
                    "Your attendance status is: " + participation.getAttendanceStatus());
        }

        // 6. Business Rule: unique (workshopId, farmerId) — 409 on duplicate
        if (feedbackRepository.existsByWorkshopIdAndFarmerId(workshopId, farmerId)) {
            throw new ConflictException(
                    "Feedback already submitted by farmerId=" + farmerId +
                    " for workshopId=" + workshopId);
        }

        // All validations passed — persist feedback
        WorkshopFeedback feedback = WorkshopFeedback.builder()
                .workshop(workshop)
                .farmerId(farmerId)
                .rating(request.getRating())
                .comments(request.getComments())
                .build();

        WorkshopFeedback saved = feedbackRepository.save(feedback);
        log.info("WorkshopFeedback id={} submitted by farmerId={} for workshopId={}",
                saved.getId(), farmerId, workshopId);
        auditLogClient.log(farmerIdFromJwt, "WORKSHOP_FEEDBACK_SUBMITTED",
                "WorkshopFeedback/" + saved.getId(),
                "workshopId=" + workshopId + ", rating=" + request.getRating());

        return feedbackMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkshopFeedbackResponse getFeedbackById(Long workshopId, Long feedbackId) {
        WorkshopFeedback feedback = findOrThrow(feedbackId);
        if (!feedback.getWorkshop().getId().equals(workshopId)) {
            throw new ResourceNotFoundException(
                    "Feedback id=" + feedbackId + " does not belong to Workshop id=" + workshopId);
        }
        return feedbackMapper.toResponse(feedback);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WorkshopFeedbackResponse> getFeedbackByWorkshop(Long workshopId, Pageable pageable) {
        if (!workshopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException("Workshop", workshopId);
        }
        return feedbackRepository.findByWorkshopId(workshopId, pageable)
                .map(feedbackMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WorkshopFeedbackResponse> getFeedbackByFarmer(Long workshopId, Long farmerId, Pageable pageable) {
        if (!workshopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException("Workshop", workshopId);
        }
        return feedbackRepository.findByWorkshopIdAndFarmerId(workshopId, farmerId, pageable)
                .map(feedbackMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkshopFeedbackSummary getFeedbackSummary(Long workshopId) {
        if (!workshopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException("Workshop", workshopId);
        }
        Double avgRating = feedbackRepository.findAvgRatingByWorkshopId(workshopId);
        long count = feedbackRepository.countByWorkshopId(workshopId);

        return WorkshopFeedbackSummary.builder()
                .workshopId(workshopId)
                .avgRating(avgRating)
                .feedbackCount(count)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkshopFeedbackResponse> getAllFeedbackInternal() {
        return feedbackRepository.findAll().stream()
                .map(feedbackMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private WorkshopFeedback findOrThrow(Long id) {
        return feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("WorkshopFeedback", id));
    }
}
