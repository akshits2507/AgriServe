package com.agriServe.metrics.client;

import com.agriServe.metrics.dto.OfficerSessionSummaryDto;
import com.agriServe.metrics.dto.ServiceEnvelope;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Slf4j
@Component
public class AdvisoryServiceClient {

    private final WebClient webClient;
    private final String advisoryServiceBaseUrl;

    public AdvisoryServiceClient(@Qualifier("loadBalancedWebClient") WebClient webClient,
                                 @Value("${clients.advisory-service.base-url}") String advisoryServiceBaseUrl) {
        this.webClient = webClient;
        this.advisoryServiceBaseUrl = advisoryServiceBaseUrl;
    }

    public OfficerSessionSummaryDto getOfficerSessionSummary(Long officerId) {
        try {
            ServiceEnvelope<OfficerSessionSummaryDto> response = webClient.get()
                    .uri(advisoryServiceBaseUrl + "/api/internal/advisory/officers/{officerId}/sessions/summary", officerId)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<ServiceEnvelope<OfficerSessionSummaryDto>>() {})
                    .block();

            if (response != null && response.getData() != null) {
                return response.getData();
            }
        } catch (WebClientResponseException ex) {
            log.error("Failed to fetch session summary for officerId={}: status={}, body={}",
                    officerId, ex.getStatusCode(), ex.getResponseBodyAsString());
        } catch (Exception ex) {
            log.error("Unexpected error fetching session summary for officerId={}", officerId, ex);
        }
        return new OfficerSessionSummaryDto(officerId, null, 0L);
    }
}
