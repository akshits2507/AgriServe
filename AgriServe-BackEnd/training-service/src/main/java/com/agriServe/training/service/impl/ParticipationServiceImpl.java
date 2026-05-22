package com.agriServe.training.service.impl;

import com.agriServe.training.client.AuditLogClient;
import com.agriServe.training.client.FarmerServiceClient;
import com.agriServe.training.client.NotificationServiceClient;
import com.agriServe.training.dto.request.ParticipationRequest;
import com.agriServe.training.dto.response.ParticipationResponse;
import com.agriServe.training.entity.Participation;
import com.agriServe.training.entity.Workshop;
import com.agriServe.training.exception.ConflictException;
import com.agriServe.training.exception.ResourceNotFoundException;
import com.agriServe.training.exception.ValidationException;
import com.agriServe.training.mapper.ParticipationMapper;
import com.agriServe.training.repository.ParticipationRepository;
import com.agriServe.training.repository.WorkshopRepository;
import com.agriServe.training.service.ParticipationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ParticipationServiceImpl implements ParticipationService {

    private final ParticipationRepository participationRepository;
    private final WorkshopRepository workshopRepository;
    private final ParticipationMapper participationMapper;
    private final NotificationServiceClient notificationClient;
    private final AuditLogClient auditLogClient;
    private final FarmerServiceClient farmerServiceClient;

    @Override
    @Transactional
    public ParticipationResponse registerFarmer(Long workshopId, Long farmerIdFromJwt) {
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Workshop", workshopId));

        if (workshop.getStatus() != Workshop.WorkshopStatus.SCHEDULED) {
            throw new ValidationException(
                "Registration is only allowed for SCHEDULED workshops. " +
                "Workshop id=" + workshopId + " is currently " + workshop.getStatus() + ".");
        }

        // Resolve actual farmerId from userId
        Long farmerId = farmerServiceClient.getFarmerIdByUserId(farmerIdFromJwt);

        // Business Rule 5: unique (workshopId, farmerId) — 409 on duplicate
        if (participationRepository.existsByWorkshopIdAndFarmerId(workshopId, farmerId)) {
            throw new ConflictException(
                    "Farmer id=" + farmerId + " is already registered for Workshop id=" + workshopId);
        }

        Participation participation = Participation.builder()
                .workshop(workshop)
                .farmerId(farmerId)
                .attendanceStatus(Participation.AttendanceStatus.REGISTERED)
                .build();

        Participation saved = participationRepository.save(participation);
        log.info("Farmer id={} registered for Workshop id={}, participationId={}",
                farmerId, workshopId, saved.getId());
        auditLogClient.log(farmerIdFromJwt, "WORKSHOP_REGISTRATION",
                "Participation/" + saved.getId(),
                "workshopId=" + workshopId + ", farmerId=" + farmerId);

        // Notify farmer: WORKSHOP_REGISTERED
        notificationClient.sendWorkshopRegisteredNotification(farmerId, workshopId);

        return participationMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ParticipationResponse getParticipationById(Long workshopId, Long participationId) {
        Participation participation = findOrThrow(participationId);
        if (!participation.getWorkshop().getId().equals(workshopId)) {
            throw new ResourceNotFoundException(
                    "Participation id=" + participationId + " does not belong to Workshop id=" + workshopId);
        }
        return participationMapper.toResponse(participation);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ParticipationResponse> getParticipantsByWorkshop(Long workshopId, Pageable pageable) {
        if (!workshopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException("Workshop", workshopId);
        }
        return participationRepository.findByWorkshopId(workshopId, pageable)
                .map(p -> enrichWithFarmerName(participationMapper.toResponse(p)));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ParticipationResponse> getParticipationsByFarmer(Long workshopId, Long farmerId, Pageable pageable) {
        if (!workshopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException("Workshop", workshopId);
        }
        return participationRepository.findByWorkshopIdAndFarmerId(workshopId, farmerId, pageable)
                .map(participationMapper::toResponse);
    }

    @Override
    @Transactional
    public ParticipationResponse updateAttendanceStatus(Long workshopId, Long participationId, ParticipationRequest request, Long userId) {
        // Use eager fetch to avoid lazy loading issues
        Participation participation = participationRepository.findByIdWithWorkshop(participationId)
                .orElseThrow(() -> new ResourceNotFoundException("Participation", participationId));
        
        if (!participation.getWorkshop().getId().equals(workshopId)) {
            throw new ResourceNotFoundException(
                    "Participation id=" + participationId + " does not belong to Workshop id=" + workshopId);
        }
        
        // Check workshop status
        Workshop workshop = participation.getWorkshop();
        if (workshop.getStatus() == Workshop.WorkshopStatus.COMPLETED
                || workshop.getStatus() == Workshop.WorkshopStatus.CANCELLED) {
            throw new ValidationException(
                    "Attendance cannot be updated for a " + workshop.getStatus() + " workshop.");
        }
        
        // Validate that attendance status is provided
        if (request.getAttendanceStatus() == null) {
            throw new ValidationException("Attendance status is required");
        }
        
        // Update the attendance status
        log.info("Updating participationId={} from {} to {}", 
                participationId, participation.getAttendanceStatus(), request.getAttendanceStatus());
        participation.setAttendanceStatus(request.getAttendanceStatus());

        Participation saved = participationRepository.save(participation);
        log.info("Successfully updated attendance status for participationId={} to {}", 
                participationId, saved.getAttendanceStatus());
        auditLogClient.log(userId, "ATTENDANCE_STATUS_UPDATED",
                "Participation/" + participationId,
                "status=" + saved.getAttendanceStatus());
        return participationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteParticipation(Long workshopId, Long participationId, Long userId) {
        Participation participation = findOrThrow(participationId);
        if (!participation.getWorkshop().getId().equals(workshopId)) {
            throw new ResourceNotFoundException(
                    "Participation id=" + participationId + " does not belong to Workshop id=" + workshopId);
        }
        participationRepository.delete(participation);
        log.info("Deleted Participation id={}", participationId);
        auditLogClient.log(userId, "PARTICIPATION_DELETED",
                "Participation/" + participationId, null);
    }

    @Override
    @Transactional(readOnly = true)
    public long countDistinctParticipantsByProgram(Long programId) {
        return participationRepository.countDistinctFarmersByProgramId(programId);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<ParticipationResponse> getAllParticipationsInternal() {
        return participationRepository.findAll().stream()
                .map(participationMapper::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Participation findOrThrow(Long id) {
        return participationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Participation", id));
    }

    private ParticipationResponse enrichWithFarmerName(ParticipationResponse response) {
        if (response.getFarmerId() != null) {
            try {
                String name = farmerServiceClient.getFarmerNameById(response.getFarmerId());
                response.setFarmerName(name);
            } catch (Exception e) {
                log.warn("Could not fetch farmer name for farmerId={}: {}", response.getFarmerId(), e.getMessage());
            }
        }
        return response;
    }
}
