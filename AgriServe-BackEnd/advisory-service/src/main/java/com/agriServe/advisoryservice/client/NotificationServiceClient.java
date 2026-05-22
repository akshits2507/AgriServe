package com.agriServe.advisoryservice.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * WebClient wrapper for synchronous calls to the Notification Service.
 * All calls use .block() as per project convention (no async messaging).
 */
@Component
@Slf4j
public class NotificationServiceClient {

    private final WebClient webClient;
    private final FarmerServiceClient farmerServiceClient;
    private final String notificationServiceBaseUrl;

    public NotificationServiceClient(@Qualifier("loadBalancedWebClient") WebClient webClient,
                                      FarmerServiceClient farmerServiceClient,
                                      @Value("${clients.notification-service.base-url}") String notificationServiceBaseUrl) {
        this.webClient = webClient;
        this.farmerServiceClient = farmerServiceClient;
        this.notificationServiceBaseUrl = notificationServiceBaseUrl;
    }

    /**
     * Posts a SESSION_SCHEDULED notification to the farmer when a session is created.
     *
     * @param farmerId  the farmer's farmerId (will be resolved to userId)
     * @param sessionId the newly created session's ID
     */
    public void sendSessionScheduledNotification(Long farmerId, Long sessionId, java.time.LocalDateTime sessionDate) {
        Long userId = farmerServiceClient.getUserIdByFarmerId(farmerId);
        String formattedDate = sessionDate != null
                ? sessionDate.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"))
                : "TBD";
        NotificationRequest payload = NotificationRequest.builder()
                .userId(userId)
                .entityId(sessionId)
                .category("SESSION_SCHEDULED")
                .message("Your advisory session (ID: " + sessionId + ") has been scheduled on " + formattedDate + ".")
                .build();

        sendNotification(payload);
    }

    /**
     * Posts a SESSION_FEEDBACK notification to the farmer when a session is completed.
     *
     * @param farmerId  the farmer's farmerId (will be resolved to userId)
     * @param sessionId the completed session's ID
     */
    public void sendSessionFeedbackNotification(Long farmerId, Long sessionId) {
        Long userId = farmerServiceClient.getUserIdByFarmerId(farmerId);
        NotificationRequest payload = NotificationRequest.builder()
                .userId(userId)
                .entityId(sessionId)
                .category("SESSION_FEEDBACK")
                .message("Your advisory session (ID: " + sessionId + ") is complete. Please submit your feedback.")
                .build();

        sendNotification(payload);
    }

    private void sendNotification(NotificationRequest payload) {
        try {
            webClient.post()
                    .uri(notificationServiceBaseUrl + "/api/internal/notifications")
                    .bodyValue(payload)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            log.info("Notification sent: category={}, userId={}, entityId={}",
                    payload.getCategory(), payload.getUserId(), payload.getEntityId());
        } catch (Exception e) {
            // Non-fatal: log and continue — notification failure must not block the main flow
            log.error("Failed to send notification [category={}, userId={}]: {}",
                    payload.getCategory(), payload.getUserId(), e.getMessage());
        }
    }
}
