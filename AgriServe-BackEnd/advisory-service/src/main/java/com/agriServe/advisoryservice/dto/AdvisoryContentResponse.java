package com.agriServe.advisoryservice.dto;

import com.agriServe.advisoryservice.entity.Category;
import com.agriServe.advisoryservice.entity.ContentStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdvisoryContentResponse {

    private Long contentId;
    private String title;
    private String description;
    private String fileName;
    private String fileContentType;
    private Category category;
    private Long uploadedBy;
    private LocalDateTime uploadedDate;
    private ContentStatus status;
}
