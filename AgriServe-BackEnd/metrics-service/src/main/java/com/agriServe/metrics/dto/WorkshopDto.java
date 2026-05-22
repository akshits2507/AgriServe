package com.agriServe.metrics.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/** Minimal Workshop projection returned by Training Service. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkshopDto {
    @JsonProperty("id")
    private Long workshopId;
    private Long programId;
    private Long officerId;
    private String status;
    private Boolean metricsCalculated;
}
