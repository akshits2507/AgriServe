package com.agriServe.metrics.client;

import com.agriServe.metrics.dto.ServiceEnvelope;
import com.agriServe.metrics.dto.UserDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class IdentityServiceClient {

    private final WebClient webClient;
    private final String identityServiceBaseUrl;

    public IdentityServiceClient(@Qualifier("loadBalancedWebClient") WebClient webClient,
                                 @Value("${clients.identity-service.base-url}") String identityServiceBaseUrl) {
        this.webClient = webClient;
        this.identityServiceBaseUrl = identityServiceBaseUrl;
    }

    public List<UserDto> getAllOfficers() {
        try {
            ServiceEnvelope<List<UserDto>> response = webClient.get()
                    .uri(identityServiceBaseUrl + "/api/internal/identity/users?role=OFFICER")
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<ServiceEnvelope<List<UserDto>>>() {})
                    .block();

            if (response != null && response.getData() != null) return response.getData();
        } catch (WebClientResponseException ex) {
            log.error("Failed to fetch officers from Identity Service: status={}, body={}",
                    ex.getStatusCode(), ex.getResponseBodyAsString());
        } catch (Exception ex) {
            log.error("Unexpected error fetching officers from Identity Service", ex);
        }
        return Collections.emptyList();
    }
}
