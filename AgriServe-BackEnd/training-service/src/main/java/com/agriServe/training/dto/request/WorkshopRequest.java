package com.agriServe.training.dto.request;

import com.agriServe.training.entity.Workshop;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class WorkshopRequest {

    @NotNull(message = "Officer ID is required")
    private Long officerId;

    @NotBlank(message = "Workshop name is required")
    @Size(max = 200, message = "Name must not exceed 200 characters")
    private String name;

    @NotBlank(message = "Location is required")
    @Size(max = 300, message = "Location must not exceed 300 characters")
    private String location;

    @NotNull(message = "Date is required")
    private LocalDate date;

    private Workshop.WorkshopStatus status;
}
