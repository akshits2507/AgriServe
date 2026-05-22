package com.agriServe.metrics.client;

import com.agriServe.metrics.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class TrainingServiceClient {

    private final WebClient webClient;
    private final String trainingServiceBaseUrl;

    public TrainingServiceClient(@Qualifier("loadBalancedWebClient") WebClient webClient,
                                 @Value("${clients.training-service.base-url}") String trainingServiceBaseUrl) {
        this.webClient = webClient;
        this.trainingServiceBaseUrl = trainingServiceBaseUrl;
    }

    public ParticipantCountDto getParticipantCount(Long programId) {
        try {
            ServiceEnvelope<Integer> response = webClient.get()
                    .uri(trainingServiceBaseUrl + "/api/internal/training/programs/{programId}/participants/count", programId)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<ServiceEnvelope<Integer>>() {})
                    .block();

            if (response != null && response.getData() != null) {
                return new ParticipantCountDto(programId, response.getData());
            }
        } catch (WebClientResponseException ex) {
            log.error("Failed to fetch participant count for programId={}: status={}, body={}",
                    programId, ex.getStatusCode(), ex.getResponseBodyAsString());
        } catch (Exception ex) {
            log.error("Unexpected error fetching participant count for programId={}", programId, ex);
        }
        return new ParticipantCountDto(programId, 0);
    }

    public List<WorkshopDto> getWorkshopsByProgram(Long programId) {
        try {
            ServiceEnvelope<List<WorkshopDto>> response = webClient.get()
                    .uri(trainingServiceBaseUrl + "/api/internal/training/workshops?programId=" + programId)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<ServiceEnvelope<List<WorkshopDto>>>() {})
                    .block();

            if (response != null && response.getData() != null) return response.getData();
        } catch (WebClientResponseException ex) {
            log.error("Failed to fetch workshops for programId={}: status={}, body={}",
                    programId, ex.getStatusCode(), ex.getResponseBodyAsString());
        } catch (Exception ex) {
            log.error("Unexpected error fetching workshops for programId={}", programId, ex);
        }
        return Collections.emptyList();
    }

    public WorkshopFeedbackSummaryDto getWorkshopFeedbackSummary(Long workshopId) {
        try {
            ServiceEnvelope<WorkshopFeedbackSummaryDto> response = webClient.get()
                    .uri(trainingServiceBaseUrl + "/api/internal/training/workshops/{workshopId}/feedback/summary", workshopId)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<ServiceEnvelope<WorkshopFeedbackSummaryDto>>() {})
                    .block();

            if (response != null && response.getData() != null) return response.getData();
        } catch (WebClientResponseException ex) {
            log.error("Failed to fetch feedback summary for workshopId={}: status={}, body={}",
                    workshopId, ex.getStatusCode(), ex.getResponseBodyAsString());
        } catch (Exception ex) {
            log.error("Unexpected error fetching feedback summary for workshopId={}", workshopId, ex);
        }
        return new WorkshopFeedbackSummaryDto(workshopId, null, 0);
    }

    public OfficerWorkshopSummaryDto getOfficerWorkshopSummary(Long officerId) {
        try {
            ServiceEnvelope<OfficerWorkshopSummaryDto> response = webClient.get()
                    .uri(trainingServiceBaseUrl + "/api/internal/training/officers/{officerId}/workshops/summary", officerId)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<ServiceEnvelope<OfficerWorkshopSummaryDto>>() {})
                    .block();

            if (response != null && response.getData() != null) return response.getData();
        } catch (WebClientResponseException ex) {
            log.error("Failed to fetch workshop summary for officerId={}: status={}, body={}",
                    officerId, ex.getStatusCode(), ex.getResponseBodyAsString());
        } catch (Exception ex) {
            log.error("Unexpected error fetching workshop summary for officerId={}", officerId, ex);
        }
        return new OfficerWorkshopSummaryDto(officerId, null, 0);
    }
}
