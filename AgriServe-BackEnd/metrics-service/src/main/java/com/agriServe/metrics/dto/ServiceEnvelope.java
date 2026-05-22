package com.agriServe.metrics.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Generic deserialisation wrapper that mirrors the standard
 * { "status": "...", "data": {...}, "message": "..." }
 * envelope returned by every AgriServe service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ServiceEnvelope<T> {
    private String status;
    private T data;
    private String message;
}
