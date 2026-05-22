package com.agriServe.training.service.impl;

import com.agriServe.training.client.AuditLogClient;
import com.agriServe.training.client.IdentityServiceClient;
import com.agriServe.training.client.NotificationServiceClient;
import com.agriServe.training.config.AgriServePrincipal;
import com.agriServe.training.dto.request.TrainingProgramRequest;
import com.agriServe.training.dto.response.TrainingProgramResponse;
import com.agriServe.training.entity.TrainingProgram;
import com.agriServe.training.exception.ResourceNotFoundException;
import com.agriServe.training.exception.ValidationException;
import com.agriServe.training.mapper.TrainingProgramMapper;
import com.agriServe.training.repository.TrainingProgramRepository;
import com.agriServe.training.service.TrainingProgramService;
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

@Service
@RequiredArgsConstructor
@Slf4j
public class TrainingProgramServiceImpl implements TrainingProgramService {

    private final TrainingProgramRepository programRepository;
    private final TrainingProgramMapper programMapper;
    private final AuditLogClient auditLogClient;
    private final NotificationServiceClient notificationServiceClient;
    private final IdentityServiceClient identityServiceClient;

    @Override
    @Transactional
    public TrainingProgramResponse createProgram(TrainingProgramRequest request) {
        validateDateRange(request);
        validateNoDuplicateTitle(request.getTitle(), null);
        validateNoScheduleCollision(request.getStartDate(), request.getEndDate(), null);
        TrainingProgram program = programMapper.toEntity(request);
        program.setStatus(TrainingProgram.ProgramStatus.UPCOMING);
        TrainingProgram saved = programRepository.save(program);
        log.info("Created TrainingProgram id={}", saved.getId());
        auditLogClient.log(currentUserId(), "PROGRAM_CREATED",
                "TrainingProgram/" + saved.getId(),
                "title=" + saved.getTitle());
        return programMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TrainingProgramResponse getProgramById(Long id) {
        return programMapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TrainingProgramResponse> getAllPrograms(Pageable pageable) {
        return programRepository.findAll(pageable).map(programMapper::toResponse);
    }

    @Override
    @Transactional
    public TrainingProgramResponse updateProgram(Long id, TrainingProgramRequest request) {
        TrainingProgram program = findOrThrow(id);
        validateDateRange(request);
        validateNoDuplicateTitle(request.getTitle(), id);
        validateNoScheduleCollision(request.getStartDate(), request.getEndDate(), id);
        programMapper.updateEntityFromRequest(request, program);
        TrainingProgram saved = programRepository.save(program);
        log.info("Updated TrainingProgram id={}", saved.getId());
        auditLogClient.log(currentUserId(), "PROGRAM_UPDATED",
                "TrainingProgram/" + id,
                "title=" + saved.getTitle());
        return programMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteProgram(Long id) {
        TrainingProgram program = findOrThrow(id);
        programRepository.delete(program);
        log.info("Deleted TrainingProgram id={}", id);
        auditLogClient.log(currentUserId(), "PROGRAM_DELETED",
                "TrainingProgram/" + id, null);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AgriServePrincipal principal) {
            return principal.getUserId();
        }
        return null;
    }

    private TrainingProgram findOrThrow(Long id) {
        return programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TrainingProgram", id));
    }

    private void validateDateRange(TrainingProgramRequest request) {
        if (request.getStartDate() != null && request.getEndDate() != null
                && request.getEndDate().isBefore(request.getStartDate())) {
            throw new ValidationException("End date must be on or after start date");
        }
    }

    private void validateNoDuplicateTitle(String title, Long excludeId) {
        boolean exists = (excludeId == null)
                ? programRepository.existsByTitleIgnoreCase(title)
                : programRepository.existsByTitleIgnoreCaseAndIdNot(title, excludeId);
        if (exists) {
            throw new ValidationException("A training program with the title '" + title + "' already exists");
        }
    }

    private void validateNoScheduleCollision(LocalDate startDate, LocalDate endDate, Long excludeId) {
        List<TrainingProgram> overlapping = (excludeId == null)
                ? programRepository.findOverlappingPrograms(startDate, endDate)
                : programRepository.findOverlappingProgramsExcludingId(startDate, endDate, excludeId);

        if (!overlapping.isEmpty()) {
            String conflictDetails = overlapping.stream()
                    .map(p -> String.format("'%s' (ID: %d, %s to %s)",
                            p.getTitle(), p.getId(), p.getStartDate(), p.getEndDate()))
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("");
            log.warn("Schedule collision detected for date range {} to {}. Conflicting programs: {}",
                    startDate, endDate, conflictDetails);
            throw new ValidationException(
                    "Training program dates overlap with existing program(s): " + conflictDetails +
                    ". Choose a different date range.");
        }
    }

    /**
     * Runs hourly to activate programs once their start date is reached.
     */
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void autoActivatePrograms() {
        LocalDate today = LocalDate.now();
        List<TrainingProgram> upcoming = programRepository
                .findByStartDateLessThanEqualAndStatus(today, TrainingProgram.ProgramStatus.UPCOMING);
        if (!upcoming.isEmpty()) {
            upcoming.forEach(p -> p.setStatus(TrainingProgram.ProgramStatus.ACTIVE));
            programRepository.saveAll(upcoming);
            log.info("Auto-activated {} training program(s)", upcoming.size());
        }
    }

    /**
     * Runs every day at midnight to automatically mark programs as COMPLETED
     * once their end date has passed.
     * Sends notifications to all managers when programs are completed.
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void autoMarkCompletedPrograms() {
        LocalDate today = LocalDate.now();
        List<TrainingProgram> expired = programRepository
                .findByEndDateBeforeAndStatusNot(today, TrainingProgram.ProgramStatus.COMPLETED);
        if (!expired.isEmpty()) {
            expired.forEach(p -> p.setStatus(TrainingProgram.ProgramStatus.COMPLETED));
            programRepository.saveAll(expired);
            log.info("Auto-completed {} training program(s)", expired.size());
            
            // Send notifications to all managers for each completed program
            List<Long> managerIds = identityServiceClient.getAllManagers();
            if (!managerIds.isEmpty()) {
                for (TrainingProgram program : expired) {
                    String endDateStr = program.getEndDate().toString();
                    for (Long managerId : managerIds) {
                        try {
                            notificationServiceClient.sendProgramCompletedNotification(
                                    managerId, program.getId(), program.getTitle(), endDateStr);
                        } catch (Exception e) {
                            log.error("Failed to send program completion notification to manager {}: {}", 
                                    managerId, e.getMessage());
                        }
                    }
                    log.info("Sent program completion notifications for program '{}' (ID: {}) to {} manager(s)", 
                            program.getTitle(), program.getId(), managerIds.size());
                }
            } else {
                log.warn("No managers found to notify about completed programs");
            }
        }
    }
}
