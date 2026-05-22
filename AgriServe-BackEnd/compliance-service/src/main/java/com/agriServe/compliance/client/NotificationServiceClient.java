package com.agriServe.compliance.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

/**
 * Client for sending notifications to the Notification Service.
 * Fails silently to avoid disrupting the primary audit creation flow.
 */
@Component
@Slf4j
public class NotificationServiceClient {

    private final WebClient defaultWebClient;
    private final String notificationServiceBaseUrl;

    private static final String NOTIFICATIONS_PATH = "/api/internal/notifications";

    public NotificationServiceClient(WebClient defaultWebClient,
                                     @Value("${clients.notification-service.base-url}") String notificationServiceBaseUrl) {
        this.defaultWebClient = defaultWebClient;
        this.notificationServiceBaseUrl = notificationServiceBaseUrl;
    }

    /**
     * Sends an AUDIT_CREATED notification to a single user (Program Manager).
     *
     * @param userId   recipient user ID (manager)
     * @param auditId  the newly created audit ID (used as entityId for navigation)
     * @param message  the notification message
     */
    public void sendAuditCreatedNotification(Long userId, Long auditId, String message) {
        try {
            Map<String, Object> payload = Map.of(
                    "userId", userId,
                    "entityId", auditId,
                    "category", "AUDIT_CREATED",
                    "message", message
            );
            defaultWebClient.post()
                    .uri(notificationServiceBaseUrl + NOTIFICATIONS_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(payload)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            log.info("AUDIT_CREATED notification sent to userId={} for auditId={}", userId, auditId);
        } catch (Exception e) {
            log.error("Failed to send AUDIT_CREATED notification to userId={} for auditId={}: {}",
                    userId, auditId, e.getMessage());
        }
    }
}

