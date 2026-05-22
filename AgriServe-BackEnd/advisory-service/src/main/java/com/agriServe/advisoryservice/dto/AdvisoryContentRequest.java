package com.agriServe.advisoryservice.dto;

import com.agriServe.advisoryservice.entity.Category;
import com.agriServe.advisoryservice.entity.ContentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdvisoryContentRequest {

    private String title;

    private String description;


    @NotNull(message = "Category is required")
    private Category category;

    private ContentStatus status;
}
