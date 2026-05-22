package com.agriServe.advisoryservice.dto;

import com.agriServe.advisoryservice.entity.Category;
import com.agriServe.advisoryservice.entity.ContentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * DTO for creating advisory content with file upload.
 * Used when uploading files via multipart/form-data
 */
@Data
public class AdvisoryContentUploadRequest {

    private String title;

    private String description;

    /**
     * The file to upload (multipart file)
     */
    private MultipartFile file;

    @NotNull(message = "Category is required")
    private Category category;

    private ContentStatus status;
}

