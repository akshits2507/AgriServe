package com.agriServe.advisoryservice.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class AuditLogClient {

    private final WebClient webClient;
    private final String identityServiceBaseUrl;

    public AuditLogClient(@Qualifier("loadBalancedWebClient") WebClient webClient,
                          @Value("${clients.identity-service.base-url}") String identityServiceBaseUrl) {
        this.webClient = webClient;
        this.identityServiceBaseUrl = identityServiceBaseUrl;
    }

    public void log(Long userId, String action, String resource, String details) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("userId", userId);
            payload.put("action", action);
            payload.put("resource", resource);
            payload.put("details", details);
            webClient.post()
                    .uri(identityServiceBaseUrl + "/api/internal/audit-logs")
                    .bodyValue(payload)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            log.debug("Audit log sent successfully: action={}, resource={}", action, resource);
        } catch (Exception e) {
            log.error("Failed to persist audit log action={} resource={}: {}", action, resource, e.getMessage(), e);
        }
    }
}
