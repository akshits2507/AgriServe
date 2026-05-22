package com.agriServe.training.client;

import com.agriServe.training.dto.request.NotificationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * WebClient for communicating with the Notification Service.
 * Uses synchronous .block() per project specification.
 */
@Component
@Slf4j
public class NotificationServiceClient {

    private final WebClient webClient;
    private final FarmerServiceClient farmerServiceClient;
    private final String notificationServiceBaseUrl;

    private static final String NOTIFICATIONS_PATH = "/api/internal/notifications";

    public NotificationServiceClient(@Qualifier("loadBalancedWebClient") WebClient webClient,
                                      FarmerServiceClient farmerServiceClient,
                                      @Value("${clients.notification-service.base-url}") String notificationServiceBaseUrl) {
        this.webClient = webClient;
        this.farmerServiceClient = farmerServiceClient;
        this.notificationServiceBaseUrl = notificationServiceBaseUrl;
    }

    /**
     * POST a single notification to the Notification Service.
     * Fails silently on error to avoid disrupting primary business flow.
     *
     * @param userId    recipient user ID
     * @param entityId  the workshop ID (for WORKSHOP_REGISTERED / WORKSHOP_FEEDBACK)
     * @param category  notification category string
     * @param message   notification message
     */
    public void sendNotification(Long userId, Long entityId, String category, String message) {
        NotificationRequest request = NotificationRequest.builder()
                .userId(userId)
                .entityId(entityId)
                .category(category)
                .message(message)
                .build();

        try {
            webClient.post()
                    .uri(notificationServiceBaseUrl + NOTIFICATIONS_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .toBodilessEntity()
                    .block();

            log.info("Notification sent: category={}, userId={}, entityId={}", category, userId, entityId);
        } catch (WebClientResponseException ex) {
            log.error("Notification Service returned error: status={}, body={}, category={}, userId={}, entityId={}",
                    ex.getStatusCode(), ex.getResponseBodyAsString(), category, userId, entityId);
        } catch (Exception ex) {
            log.error("Failed to send notification to Notification Service: category={}, userId={}, entityId={}, error={}",
                    category, userId, entityId, ex.getMessage(), ex);
        }
    }

    /**
     * Strict variant used for critical notifications where silent failure is not acceptable.
     */
    public void sendNotificationStrict(Long userId, Long entityId, String category, String message) {
        NotificationRequest request = NotificationRequest.builder()
                .userId(userId)
                .entityId(entityId)
                .category(category)
                .message(message)
                .build();

        try {
            webClient.post()
                    .uri(notificationServiceBaseUrl + NOTIFICATIONS_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .toBodilessEntity()
                    .block();

            log.info("Notification sent (strict): category={}, userId={}, entityId={}", category, userId, entityId);
        } catch (WebClientResponseException ex) {
            String detail = String.format("Notification service error status=%s body=%s", ex.getStatusCode(), ex.getResponseBodyAsString());
            log.error("Strict notification failed: category={}, userId={}, entityId={}, {}",
                    category, userId, entityId, detail);
            throw new IllegalStateException("Failed to send notification: " + detail, ex);
        } catch (Exception ex) {
            log.error("Strict notification failed: category={}, userId={}, entityId={}, error={}",
                    category, userId, entityId, ex.getMessage(), ex);
            throw new IllegalStateException("Failed to send notification: " + ex.getMessage(), ex);
        }
    }

    /**
     * Send WORKSHOP_REGISTERED notification when a farmer registers for a workshop.
     */
    public void sendWorkshopRegisteredNotification(Long farmerId, Long workshopId) {
        Long userId = farmerServiceClient.getUserIdByFarmerId(farmerId);
        String message = String.format(
                "You have successfully registered for Workshop ID: %d. We look forward to seeing you!", workshopId);
        sendNotification(userId, workshopId, "WORKSHOP_REGISTERED", message);
    }

    /**
     * Send WORKSHOP_FEEDBACK notification to a single attended farmer after workshop completion.
     * Called in a loop for each attended farmer when Workshop.Status is updated to COMPLETED.
     */
    public void sendWorkshopFeedbackNotification(Long farmerId, Long workshopId) {
        Long userId = farmerServiceClient.getUserIdByFarmerId(farmerId);
        String message = String.format(
                "The workshop (ID: %d) has been completed. Please share your feedback to help us improve!", workshopId);
        sendNotification(userId, workshopId, "WORKSHOP_FEEDBACK", message);
    }

    /**
     * Send WORKSHOP_ASSIGNED notification when an officer is assigned to a workshop.
     * Called when a manager creates a workshop and assigns an officer.
     */
    public void sendWorkshopAssignedNotification(Long officerId, Long workshopId, String programName,
                                                  String workshopDate, String location) {
        String message = String.format(
                "You have been assigned to conduct a workshop for program '%s' on %s at %s. Workshop ID: %d",
                programName, workshopDate, location, workshopId);
        // Officer assignment is critical, so do not swallow failures.
        sendNotificationStrict(officerId, workshopId, "WORKSHOP_ASSIGNED", message);
    }

    /**
     * Send PROGRAM_COMPLETED notification to a manager when a training program is completed.
     * Called automatically when a program's end date has passed.
     */
    public void sendProgramCompletedNotification(Long managerId, Long programId, String programTitle, String endDate) {
        String message = String.format(
                "Training program '%s' (ID: %d) has been completed on %s. Please review the program outcomes and feedback.",
                programTitle, programId, endDate);
        sendNotification(managerId, programId, "PROGRAM_COMPLETED", message);
    }
}
