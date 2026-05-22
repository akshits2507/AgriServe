package com.agriServe.training.service.impl;

import com.agriServe.training.client.AuditLogClient;
import com.agriServe.training.client.NotificationServiceClient;
import com.agriServe.training.client.IdentityServiceClient;
import com.agriServe.training.config.AgriServePrincipal;
import com.agriServe.training.dto.request.WorkshopRequest;
import com.agriServe.training.dto.response.OfficerWorkshopSummaryDto;
import com.agriServe.training.dto.response.WorkshopResponse;
import com.agriServe.training.dto.response.WorkshopSummary;
import com.agriServe.training.entity.Participation;
import com.agriServe.training.entity.TrainingProgram;
import com.agriServe.training.entity.Workshop;
import com.agriServe.training.exception.ResourceNotFoundException;
import com.agriServe.training.exception.ValidationException;
import com.agriServe.training.mapper.WorkshopMapper;
import com.agriServe.training.repository.ParticipationRepository;
import com.agriServe.training.repository.TrainingProgramRepository;
import com.agriServe.training.repository.WorkshopFeedbackRepository;
import com.agriServe.training.repository.WorkshopRepository;
import com.agriServe.training.service.WorkshopService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkshopServiceImpl implements WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final TrainingProgramRepository programRepository;
    private final ParticipationRepository participationRepository;
    private final WorkshopFeedbackRepository feedbackRepository;
    private final WorkshopMapper workshopMapper;
    private final NotificationServiceClient notificationClient;
    private final AuditLogClient auditLogClient;
    private final IdentityServiceClient identityServiceClient;

    @Override
    @Transactional
    public WorkshopResponse createWorkshop(Long programId, WorkshopRequest request) {
        TrainingProgram program = programRepository.findById(programId)
                .orElseThrow(() -> new ResourceNotFoundException("TrainingProgram", programId));

        // Validation 1: program must be ACTIVE or UPCOMING
        if (program.getStatus() != TrainingProgram.ProgramStatus.ACTIVE
                && program.getStatus() != TrainingProgram.ProgramStatus.UPCOMING) {
            throw new ValidationException(
                    "Workshops can only be created for ACTIVE or UPCOMING programs. " +
                    "Current status: " + program.getStatus());
        }

        // Validation 2: workshop date must fall within the program's date range
        if (request.getDate() != null) {
            if (request.getDate().isBefore(program.getStartDate())) {
                throw new ValidationException(
                        "Workshop date cannot be before the program start date (" + program.getStartDate() + ")");
            }
            if (request.getDate().isAfter(program.getEndDate())) {
                throw new ValidationException(
                        "Workshop date cannot be after the program end date (" + program.getEndDate() + ")");
            }
        }

        // Validation 3: Officer ID must be provided (already validated by @NotNull but double-check)
        if (request.getOfficerId() == null) {
            throw new ValidationException("Officer ID is required for workshop creation");
        }

        // Validation 4: Officer must exist and have OFFICER role
        IdentityServiceClient.UserValidationResult validationResult = identityServiceClient.validateOfficer(request.getOfficerId());
        if (!validationResult.isValid()) {
            throw new ValidationException(validationResult.getErrorMessage());
        }

        // Validation 5: Officer cannot have another workshop at same date (collision check)
        if (request.getDate() != null && workshopRepository.existsByOfficerIdAndDate(request.getOfficerId(), request.getDate())) {
            throw new ValidationException(
                    "Officer ID " + request.getOfficerId() +
                    " already has a workshop scheduled on " + request.getDate() +
                    ". An officer can only conduct one workshop per day.");
        }

        // Validation 6: no two workshops of the same program on the same date
        if (request.getDate() != null && workshopRepository.existsByProgramIdAndDate(programId, request.getDate())) {
            throw new ValidationException(
                    "A workshop for this program is already scheduled on " + request.getDate());
        }

        Workshop workshop = workshopMapper.toEntity(request);
        workshop.setProgram(program);
        if (workshop.getStatus() == null) {
            workshop.setStatus(Workshop.WorkshopStatus.SCHEDULED);
        }

        Workshop saved = workshopRepository.save(workshop);
        log.info("Created Workshop id={} under Program id={} assigned to officerId={}",
                saved.getId(), programId, saved.getOfficerId());

        // Best-effort notification
        try {
            notificationClient.sendWorkshopAssignedNotification(
                    saved.getOfficerId(),
                    saved.getId(),
                    program.getTitle(),
                    saved.getDate() != null ? saved.getDate().toString() : "TBD",
                    saved.getLocation() != null ? saved.getLocation() : "TBD"
            );
        } catch (Exception ex) {
            log.error("Workshop created but officer notification failed: workshopId={}, officerId={}, programId={}, error={}",
                    saved.getId(), saved.getOfficerId(), programId, ex.getMessage(), ex);
        }

        auditLogClient.log(currentUserId(), "WORKSHOP_CREATED",
                "Workshop/" + saved.getId(),
                "programId=" + programId + ", officerId=" + saved.getOfficerId() + ", location=" + saved.getLocation());
        // set officerName from the validation result name we already fetched
        WorkshopResponse response = workshopMapper.toResponse(saved);
        response.setOfficerName(validationResult.getOfficerName() != null
                ? validationResult.getOfficerName() : "Officer #" + saved.getOfficerId());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public WorkshopResponse getWorkshopById(Long programId, Long workshopId) {
        Workshop workshop = findOrThrow(workshopId);
        if (!workshop.getProgram().getId().equals(programId)) {
            throw new ResourceNotFoundException(
                    "Workshop id=" + workshopId + " does not belong to program id=" + programId);
        }
        return toEnrichedResponse(workshop);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WorkshopResponse> getWorkshopsByProgram(Long programId, Pageable pageable) {
        if (!programRepository.existsById(programId)) {
            throw new ResourceNotFoundException("TrainingProgram", programId);
        }
        return workshopRepository.findByProgramId(programId, pageable)
                .map(this::toEnrichedResponse);
    }

    @Override
    @Transactional
    public WorkshopResponse updateWorkshop(Long programId, Long workshopId, WorkshopRequest request) {
        Workshop workshop = findOrThrow(workshopId);
        if (!workshop.getProgram().getId().equals(programId)) {
            throw new ResourceNotFoundException(
                    "Workshop id=" + workshopId + " does not belong to program id=" + programId);
        }

        // Validation: If officer ID is being changed, validate the new officer
        Long previousOfficerId = workshop.getOfficerId();
        if (request.getOfficerId() != null && !request.getOfficerId().equals(previousOfficerId)) {
            IdentityServiceClient.UserValidationResult validationResult = identityServiceClient.validateOfficer(request.getOfficerId());
            if (!validationResult.isValid()) {
                throw new ValidationException(validationResult.getErrorMessage());
            }
        }

        // Validation: If date is being changed, check collisions
        if (request.getDate() != null && !request.getDate().equals(workshop.getDate())) {
            TrainingProgram program = workshop.getProgram();

            // Check date is within program range
            if (request.getDate().isBefore(program.getStartDate())) {
                throw new ValidationException(
                        "Workshop date cannot be before the program start date (" + program.getStartDate() + ")");
            }
            if (request.getDate().isAfter(program.getEndDate())) {
                throw new ValidationException(
                        "Workshop date cannot be after the program end date (" + program.getEndDate() + ")");
            }

            // Check officer collision (excluding current workshop)
            Long officerIdToCheck = request.getOfficerId() != null ? request.getOfficerId() : workshop.getOfficerId();
            if (workshopRepository.existsByOfficerIdAndDateAndIdNot(officerIdToCheck, request.getDate(), workshopId)) {
                throw new ValidationException(
                        "Officer ID " + officerIdToCheck +
                        " already has another workshop scheduled on " + request.getDate());
            }

            // Check program date collision (excluding current workshop)
            if (workshopRepository.existsByProgramIdAndDateAndIdNot(programId, request.getDate(), workshopId)) {
                throw new ValidationException(
                        "Another workshop for this program is already scheduled on " + request.getDate());
            }
        }

        Workshop.WorkshopStatus previousStatus = workshop.getStatus();

        workshopMapper.updateEntityFromRequest(request, workshop);
        Workshop saved = workshopRepository.save(workshop);

        // If officer was changed, notify the new officer
        if (request.getOfficerId() != null && !request.getOfficerId().equals(previousOfficerId)) {
            try {
                notificationClient.sendWorkshopAssignedNotification(
                        saved.getOfficerId(),
                        saved.getId(),
                        saved.getProgram().getTitle(),
                        saved.getDate() != null ? saved.getDate().toString() : "TBD",
                        saved.getLocation() != null ? saved.getLocation() : "TBD"
                );
                log.info("Notified new officer {} about workshop {} reassignment", saved.getOfficerId(), saved.getId());
            } catch (Exception ex) {
                log.error("Workshop updated but reassignment notification failed: workshopId={}, officerId={}, programId={}, error={}",
                        saved.getId(), saved.getOfficerId(), programId, ex.getMessage(), ex);
            }
        }

        log.info("Updated Workshop id={}", workshopId);
        auditLogClient.log(currentUserId(), "WORKSHOP_UPDATED",
                "Workshop/" + workshopId,
                "previousStatus=" + previousStatus + ", newStatus=" + saved.getStatus());

        // Business Rule 13: when status transitions to COMPLETED, notify all ATTENDED farmers
        boolean transitionedToCompleted =
                previousStatus != Workshop.WorkshopStatus.COMPLETED
                && saved.getStatus() == Workshop.WorkshopStatus.COMPLETED;

        if (transitionedToCompleted) {
            sendFeedbackNotificationsToAttendedFarmers(workshopId);
        }

        return toEnrichedResponse(saved);
    }

    @Override
    @Transactional
    public WorkshopResponse updateWorkshopStatus(Long programId, Long workshopId, Workshop.WorkshopStatus status) {
        Workshop workshop = findOrThrow(workshopId);
        if (!workshop.getProgram().getId().equals(programId)) {
            throw new ResourceNotFoundException(
                    "Workshop id=" + workshopId + " does not belong to program id=" + programId);
        }
        Workshop.WorkshopStatus previousStatus = workshop.getStatus();
        workshop.setStatus(status);
        Workshop saved = workshopRepository.save(workshop);
        log.info("Updated Workshop id={} status to {}", workshopId, status);
        auditLogClient.log(currentUserId(), "WORKSHOP_STATUS_UPDATED",
                "Workshop/" + workshopId,
                "previousStatus=" + previousStatus + ", newStatus=" + status);

        if (previousStatus != Workshop.WorkshopStatus.COMPLETED
                && status == Workshop.WorkshopStatus.COMPLETED) {
            sendFeedbackNotificationsToAttendedFarmers(workshopId);
        }

        return toEnrichedResponse(saved);
    }

    @Override
    @Transactional
    public void deleteWorkshop(Long programId, Long workshopId) {
        Workshop workshop = findOrThrow(workshopId);
        if (!workshop.getProgram().getId().equals(programId)) {
            throw new ResourceNotFoundException(
                    "Workshop id=" + workshopId + " does not belong to program id=" + programId);
        }
        workshopRepository.delete(workshop);
        log.info("Deleted Workshop id={}", workshopId);
        auditLogClient.log(currentUserId(), "WORKSHOP_DELETED",
                "Workshop/" + workshopId, null);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkshopSummary getWorkshopSummary(Long workshopId) {
        Workshop workshop = findOrThrow(workshopId);

        long totalRegistered = participationRepository.findByWorkshopId(workshopId, Pageable.unpaged()).getTotalElements();
        long totalAttended = participationRepository
                .findByWorkshopIdAndAttendanceStatus(workshopId, Participation.AttendanceStatus.ATTENDED)
                .size();
        Double avgRating = feedbackRepository.findAvgRatingByWorkshopId(workshopId);
        long feedbackCount = feedbackRepository.countByWorkshopId(workshopId);

        return WorkshopSummary.builder()
                .workshopId(workshop.getId())
                .programId(workshop.getProgram().getId())
                .officerId(workshop.getOfficerId())
                .location(workshop.getLocation())
                .date(workshop.getDate())
                .status(workshop.getStatus())
                .totalRegistered(totalRegistered)
                .totalAttended(totalAttended)
                .avgFeedbackRating(avgRating)
                .feedbackCount(feedbackCount)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkshopResponse> getWorkshopsByProgram(Long programId) {
        if (!programRepository.existsById(programId)) {
            throw new ResourceNotFoundException("TrainingProgram", programId);
        }
        return workshopRepository.findByProgramId(programId)
                .stream()
                .map(this::toEnrichedResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<Long> getProgramIdsWithWorkshopsCompletedOn(java.time.LocalDate date) {
        return workshopRepository.findDistinctProgramIdsByCompletedDate(date);
    }

    @Override
    @Transactional(readOnly = true)
    public OfficerWorkshopSummaryDto getOfficerWorkshopSummary(Long officerId) {
        Long workshopCount = feedbackRepository.countWorkshopsByOfficerId(officerId);
        Double avgRating = feedbackRepository.findAvgRatingByOfficerId(officerId);
        return OfficerWorkshopSummaryDto.builder()
                .officerId(officerId)
                .totalWorkshops(workshopCount != null ? workshopCount : 0L)
                .avgRating(avgRating != null ? avgRating : 0.0)
                .build();
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    /**
     * Runs every hour to automatically mark workshops as IN_PROGRESS
     * when their scheduled date is reached.
     */
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void autoMarkWorkshopsInProgress() {
        LocalDate today = LocalDate.now();
        List<Workshop> scheduledWorkshops = workshopRepository
                .findByDateAndStatus(today, Workshop.WorkshopStatus.SCHEDULED);

        if (!scheduledWorkshops.isEmpty()) {
            scheduledWorkshops.forEach(w -> w.setStatus(Workshop.WorkshopStatus.IN_PROGRESS));
            workshopRepository.saveAll(scheduledWorkshops);
            log.info("Auto-marked {} workshop(s) as IN_PROGRESS for date {}",
                    scheduledWorkshops.size(), today);

            // Log each workshop for audit purposes
            for (Workshop workshop : scheduledWorkshops) {
                auditLogClient.log(null, "WORKSHOP_AUTO_STARTED",
                        "Workshop/" + workshop.getId(),
                        "date=" + workshop.getDate() + ", location=" + workshop.getLocation());
            }
        }
    }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AgriServePrincipal principal) {
            return principal.getUserId();
        }
        return null;
    }

    private Workshop findOrThrow(Long id) {
        return workshopRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workshop", id));
    }

    /** Converts entity to response and enriches officerName from identity-service. */
    private WorkshopResponse toEnrichedResponse(Workshop workshop) {
        WorkshopResponse response = workshopMapper.toResponse(workshop);
        if (workshop.getOfficerId() != null) {
            String name = identityServiceClient.getOfficerName(workshop.getOfficerId());
            response.setOfficerName(name != null ? name : "Officer #" + workshop.getOfficerId());
        }
        return response;
    }

    /**
     * Business Rule 13:
     * Query all Participation records WHERE workshopId = X AND attendanceStatus = ATTENDED,
     * then loop through each farmerId and POST one WORKSHOP_FEEDBACK notification per farmer.
     * Each notification is a separate WebClient call to the Notification Service.
     */
    private void sendFeedbackNotificationsToAttendedFarmers(Long workshopId) {
        List<Participation> attendedParticipants = participationRepository
                .findByWorkshopIdAndAttendanceStatus(workshopId, Participation.AttendanceStatus.ATTENDED);

        log.info("Workshop id={} marked COMPLETED — sending WORKSHOP_FEEDBACK notifications to {} attended farmers",
                workshopId, attendedParticipants.size());

        for (Participation participation : attendedParticipants) {
            Long farmerId = participation.getFarmerId();
            log.debug("Sending WORKSHOP_FEEDBACK notification to farmerId={} for workshopId={}", farmerId, workshopId);
            notificationClient.sendWorkshopFeedbackNotification(farmerId, workshopId);
        }

        log.info("Finished sending WORKSHOP_FEEDBACK notifications for workshopId={}", workshopId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkshopResponse> getAllWorkshopsInternal() {
        return workshopRepository.findAll().stream()
                .map(this::toEnrichedResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void markWorkshopsMetricsCalculated(List<Long> workshopIds) {
        if (workshopIds == null || workshopIds.isEmpty()) return;
        workshopRepository.markMetricsCalculated(workshopIds);
        log.info("Marked {} workshop(s) as metricsCalculated=true", workshopIds.size());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getProgramIdsWithUncalculatedWorkshops() {
        // Return all ACTIVE program IDs — metrics-service will handle workshop filtering
        List<TrainingProgram> activePrograms = programRepository
                .findByStatus(TrainingProgram.ProgramStatus.ACTIVE, Pageable.unpaged())
                .getContent();

        List<Long> programIds = activePrograms.stream()
                .map(TrainingProgram::getId)
                .collect(Collectors.toList());

        log.info("Found {} ACTIVE program(s)", programIds.size());
        return programIds;
    }
}
