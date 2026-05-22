package com.agriServe.compliance.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

/**
 * Client for fetching user data from the Identity Service.
 * Used to retrieve Manager user IDs for audit notifications.
 */
@Component
@Slf4j
public class IdentityServiceClient {

    private final WebClient defaultWebClient;
    private final String identityServiceBaseUrl;

    public IdentityServiceClient(WebClient defaultWebClient,
                                 @Value("${clients.identity-service.base-url}") String identityServiceBaseUrl) {
        this.defaultWebClient = defaultWebClient;
        this.identityServiceBaseUrl = identityServiceBaseUrl;
    }

    /**
     * Returns user IDs of all users with the given role.
     */
    @SuppressWarnings("unchecked")
    public List<Long> getUserIdsByRole(String role) {
        try {
            Map<String, Object> response = defaultWebClient.get()
                    .uri(identityServiceBaseUrl + "/api/internal/identity/users?role=" + role)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            if (response == null) return List.of();
            List<Map<String, Object>> users = (List<Map<String, Object>>) response.get("data");
            if (users == null) return List.of();
            return users.stream()
                    .filter(u -> u.get("userId") != null)
                    .map(u -> Long.parseLong(u.get("userId").toString()))
                    .toList();
        } catch (Exception e) {
            log.error("Failed to fetch userIds for role={}: {}", role, e.getMessage());
            return List.of();
        }
    }
}

