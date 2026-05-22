package com.agriServe.training.client;

import com.agriServe.training.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Component
@Slf4j
public class FarmerServiceClient {

    private final WebClient webClient;
    private final String farmerServiceBaseUrl;

    public FarmerServiceClient(@Qualifier("loadBalancedWebClient") WebClient webClient,
                               @Value("${clients.farmer-service.base-url}") String farmerServiceBaseUrl) {
        this.webClient = webClient;
        this.farmerServiceBaseUrl = farmerServiceBaseUrl;
    }

    public Long getFarmerIdByUserId(Long userId) {
        try {
            Map<String, Object> response = webClient.get()
                    .uri(farmerServiceBaseUrl + "/api/internal/farmers/by-user/" + userId)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            if (response != null && response.get("data") != null) {
                return Long.valueOf(response.get("data").toString());
            }
            throw new ResourceNotFoundException("Farmer profile not found for userId: " + userId);
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to resolve farmerId for userId={}: {}", userId, e.getMessage());
            throw new ResourceNotFoundException("Farmer profile not found for userId: " + userId);
        }
    }

    public Long getUserIdByFarmerId(Long farmerId) {
        try {
            Map<String, Object> response = webClient.get()
                    .uri(farmerServiceBaseUrl + "/api/internal/farmers/" + farmerId + "/user-id")
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            if (response != null && response.get("data") != null) {
                return Long.valueOf(response.get("data").toString());
            }
            throw new ResourceNotFoundException("User not found for farmerId: " + farmerId);
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to resolve userId for farmerId={}: {}", farmerId, e.getMessage());
            throw new ResourceNotFoundException("User not found for farmerId: " + farmerId);
        }
    }

    public String getFarmerNameById(Long farmerId) {
        try {
            Map<String, Object> response = webClient.get()
                    .uri(farmerServiceBaseUrl + "/api/internal/farmers/" + farmerId + "/name")
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();
            if (response != null && response.get("data") != null) {
                return response.get("data").toString();
            }
            return "Farmer #" + farmerId;
        } catch (Exception e) {
            log.warn("Failed to resolve name for farmerId={}: {}", farmerId, e.getMessage());
            return "Farmer #" + farmerId;
        }
    }
}
