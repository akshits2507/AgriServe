package com.agriServe.training.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * Client for Identity Service interactions
 */
@Component
@Slf4j
public class IdentityServiceClient {

    private final WebClient.Builder webClientBuilder;
    private final String identityServiceBaseUrl;

    public IdentityServiceClient(WebClient.Builder webClientBuilder,
                                 @Value("${clients.identity-service.base-url}") String identityServiceBaseUrl) {
        this.webClientBuilder = webClientBuilder;
        this.identityServiceBaseUrl = identityServiceBaseUrl;
    }

    /**
     * Validates if a user exists and has the OFFICER role.
     * Uses the internal endpoint which doesn't require JWT authentication.
     *
     * @param userId the user ID to validate
     * @return UserValidationResult containing validation status and specific error message
     */
    public UserValidationResult validateOfficer(Long userId) {
        try {
            String url = identityServiceBaseUrl + "/api/internal/users/" + userId;
            log.debug("Validating officer userId={} via internal endpoint", userId);

            ApiResponse response = webClientBuilder.build()
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(ApiResponse.class)
                    .block();

            if (response == null || response.getData() == null) {
                log.warn("Officer validation failed: userId={} returned null response", userId);
                return UserValidationResult.userNotFound(userId);
            }

            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> userData = (java.util.Map<String, Object>) response.getData();
            String role = (String) userData.get("role");
            String name = (String) userData.get("name");

            if (role == null) {
                log.warn("Officer validation failed: userId={} has no role", userId);
                return UserValidationResult.userNotFound(userId);
            }

            boolean isOfficer = "OFFICER".equalsIgnoreCase(role);

            if (!isOfficer) {
                log.debug("Officer validation failed: userId={} exists but has role={} (not OFFICER)", userId, role);
                return UserValidationResult.notAnOfficer(userId, role);
            }

            log.debug("Officer validation successful for userId={}, name={}", userId, name);
            return UserValidationResult.valid(name);

        } catch (WebClientResponseException.NotFound e) {
            log.warn("Officer validation failed: userId={} not found (404)", userId);
            return UserValidationResult.userNotFound(userId);
        } catch (Exception e) {
            log.error("Failed to validate officer userId={}: {}", userId, e.getMessage());
            return UserValidationResult.error(userId, e.getMessage());
        }
    }

    /**
     * Fetches the name of an officer by userId from the internal endpoint.
     * Returns null if not found or on error.
     */
    public String getOfficerName(Long userId) {
        try {
            String url = identityServiceBaseUrl + "/api/internal/users/" + userId;
            ApiResponse response = webClientBuilder.build()
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(ApiResponse.class)
                    .block();
            if (response == null || response.getData() == null) return null;
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> userData = (java.util.Map<String, Object>) response.getData();
            return (String) userData.get("name");
        } catch (Exception e) {
            log.warn("Could not fetch officer name for userId={}: {}", userId, e.getMessage());
            return null;
        }
    }

    /**
     * Get all users with MANAGER role.
     * Used for sending notifications to all managers.
     *
     * @return list of user IDs with MANAGER role
     */
    public java.util.List<Long> getAllManagers() {
        try {
            String url = identityServiceBaseUrl + "/api/internal/identity/users?role=MANAGER";
            log.debug("Fetching all managers from identity service");

            ApiResponse response = webClientBuilder.build()
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(ApiResponse.class)
                    .block();

            if (response == null || response.getData() == null) {
                log.warn("Failed to fetch managers: null response");
                return java.util.Collections.emptyList();
            }

            // Cast data to list of user data maps
            @SuppressWarnings("unchecked")
            java.util.List<java.util.Map<String, Object>> usersData =
                (java.util.List<java.util.Map<String, Object>>) response.getData();

            java.util.List<Long> managerIds = new java.util.ArrayList<>();
            for (java.util.Map<String, Object> userData : usersData) {
                Object userIdObj = userData.get("userId");
                if (userIdObj != null) {
                    Long userId = userIdObj instanceof Integer
                        ? ((Integer) userIdObj).longValue()
                        : (Long) userIdObj;
                    managerIds.add(userId);
                }
            }

            log.debug("Found {} manager(s)", managerIds.size());
            return managerIds;

        } catch (Exception e) {
            log.error("Failed to fetch managers: {}", e.getMessage());
            return java.util.Collections.emptyList();
        }
    }

    /**
     * Result object containing validation status and error message
     */
    @lombok.Getter
    public static class UserValidationResult {
        private final boolean valid;
        private final String errorMessage;
        private final String officerName;

        private UserValidationResult(boolean valid, String errorMessage, String officerName) {
            this.valid = valid;
            this.errorMessage = errorMessage;
            this.officerName = officerName;
        }

        public static UserValidationResult valid(String officerName) {
            return new UserValidationResult(true, null, officerName);
        }

        public static UserValidationResult userNotFound(Long userId) {
            return new UserValidationResult(false, "User with ID " + userId + " does not exist", null);
        }

        public static UserValidationResult notAnOfficer(Long userId, String actualRole) {
            return new UserValidationResult(false,
                "User with ID " + userId + " is not an OFFICER (current role: " + actualRole + ")", null);
        }

        public static UserValidationResult error(Long userId, String errorDetail) {
            return new UserValidationResult(false,
                "Failed to validate user ID " + userId + ": " + errorDetail, null);
        }
    }

    // DTO classes for deserialization
    @lombok.Data
    public static class ApiResponse {
        private String status;
        private Object data;
        private String message;
    }
}

