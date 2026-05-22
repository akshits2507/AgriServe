package com.agriServe.training.scheduler;

import com.agriServe.training.client.NotificationServiceClient;
import com.agriServe.training.entity.Participation;
import com.agriServe.training.entity.Workshop;
import com.agriServe.training.repository.ParticipationRepository;
import com.agriServe.training.repository.WorkshopRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class WorkshopScheduler {

    private final WorkshopRepository workshopRepository;
    private final ParticipationRepository participationRepository;
    private final NotificationServiceClient notificationClient;

    /**
     * Runs daily at midnight.
     * Auto-completes workshops still SCHEDULED or IN_PROGRESS 1 day after their date,
     * giving the officer time to mark attendance on the workshop day.
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void autoCompleteOverdueWorkshops() {
        List<Workshop> overdueWorkshops = workshopRepository.findByStatusInAndDateBefore(
                List.of(Workshop.WorkshopStatus.SCHEDULED, Workshop.WorkshopStatus.IN_PROGRESS),
                LocalDate.now().minusDays(1));

        if (overdueWorkshops.isEmpty()) {
            log.debug("[SCHEDULER] No overdue workshops to complete.");
            return;
        }

        log.info("[SCHEDULER] Auto-completing {} overdue workshop(s).", overdueWorkshops.size());

        for (Workshop workshop : overdueWorkshops) {
            workshop.setStatus(Workshop.WorkshopStatus.COMPLETED);
            workshopRepository.save(workshop);
            log.info("[SCHEDULER] Workshop id={} auto-completed.", workshop.getId());

            List<Participation> attended = participationRepository
                    .findByWorkshopIdAndAttendanceStatus(workshop.getId(), Participation.AttendanceStatus.ATTENDED);

            for (Participation participation : attended) {
                notificationClient.sendWorkshopFeedbackNotification(
                        participation.getFarmerId(), workshop.getId());
            }

            log.info("[SCHEDULER] Sent WORKSHOP_FEEDBACK notifications to {} farmer(s) for workshopId={}",
                    attended.size(), workshop.getId());
        }
    }
}
