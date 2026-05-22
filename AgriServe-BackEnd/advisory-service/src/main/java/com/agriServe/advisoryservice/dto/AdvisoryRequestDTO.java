package com.agriServe.advisoryservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdvisoryRequestDTO {

    @NotBlank(message = "Topic is required")
    private String topic;

    private String description;
}
