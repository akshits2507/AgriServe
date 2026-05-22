package com.agriServe.compliance.client;

import com.agriServe.compliance.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Client for validating entities from other microservices.
 * Used to ensure that the entityId referenced in a compliance record actually exists.
 */
@Component
@Slf4j
public class EntityValidationClient {

    private final WebClient defaultWebClient;
    private final String advisoryServiceBaseUrl;
    private final String trainingServiceBaseUrl;

    public EntityValidationClient(WebClient defaultWebClient,
                                  @Value("${clients.advisory-service.base-url}") String advisoryServiceBaseUrl,
                                  @Value("${clients.training-service.base-url}") String trainingServiceBaseUrl) {
        this.defaultWebClient = defaultWebClient;
        this.advisoryServiceBaseUrl = advisoryServiceBaseUrl;
        this.trainingServiceBaseUrl = trainingServiceBaseUrl;
    }

    /**
     * Validates that an Advisory Session exists.
     *
     * @param sessionId the session ID to validate
     * @throws ResourceNotFoundException if the session does not exist
     */
    public void validateAdvisorySession(Long sessionId) {
        log.debug("Validating Advisory Session with ID: {}", sessionId);
        try {
            Boolean exists = defaultWebClient
                    .get()
                    .uri(advisoryServiceBaseUrl + "/api/internal/advisory/sessions/{id}", sessionId)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(),
                        response -> Mono.error(new ResourceNotFoundException("Advisory Session", sessionId)))
                    .bodyToMono(Object.class)
                    .map(response -> true)
                    .block();
            if (exists == null || !exists) {
                throw new ResourceNotFoundException("Advisory Session", sessionId);
            }
        } catch (ResourceNotFoundException ex) {
            throw ex;
        } catch (Exception e) {
            log.warn("Could not validate Advisory Session id={}: {}. Proceeding with creation.", sessionId, e.getMessage());
        }
    }

    /**
     * Validates that a Training Workshop exists.
     *
     * @param workshopId the workshop ID to validate
     * @throws ResourceNotFoundException if the workshop does not exist
     */
    public void validateTrainingWorkshop(Long workshopId) {
        log.debug("Validating Training Workshop with ID: {}", workshopId);
        try {
            Boolean exists = defaultWebClient
                    .get()
                    .uri(trainingServiceBaseUrl + "/api/internal/training/workshops/{id}/summary", workshopId)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(),
                        response -> Mono.error(new ResourceNotFoundException("Training Workshop", workshopId)))
                    .bodyToMono(Object.class)
                    .map(response -> true)
                    .block();
            if (exists == null || !exists) {
                throw new ResourceNotFoundException("Training Workshop", workshopId);
            }
        } catch (ResourceNotFoundException ex) {
            throw ex;
        } catch (Exception e) {
            log.warn("Could not validate Training Workshop id={}: {}. Proceeding with creation.", workshopId, e.getMessage());
        }
    }

    /**
     * Validates an entity based on its type and ID.
     *
     * @param type the entity type (ADVISORY or TRAINING or WORKSHOP)
     * @param entityId the entity ID to validate
     * @throws ResourceNotFoundException if the entity does not exist
     */
    public void validateEntity(String type, Long entityId) {
        log.debug("Validating entity type={} with ID: {}", type, entityId);

        if ("ADVISORY".equalsIgnoreCase(type)) {
            validateAdvisorySession(entityId);
        } else if ("TRAINING".equalsIgnoreCase(type)) {
            validateTrainingWorkshop(entityId);
        } else if("WORKSHOP".equalsIgnoreCase(type)) {
            validateTrainingWorkshop(entityId);
        } else {
            throw new IllegalArgumentException("Unknown entity type: " + type);
        }
    }
}

