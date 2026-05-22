package com.agriServe.advisoryservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for file storage
 */
@Component
@ConfigurationProperties(prefix = "app.file")
@Data
public class FileStorageConfig {

    /**
     * Directory where uploaded files are stored (default: uploads)
     */
    private String uploadDir = "uploads";

    /**
     * Maximum file size in bytes (default: 50MB = 52428800 bytes)
     */
    private long maxFileSize = 52428800L;

    /**
     * Comma-separated list of allowed file extensions
     */
    private String allowedExtensions = "pdf,doc,docx,txt,jpg,jpeg,png,xlsx,xls";
}

