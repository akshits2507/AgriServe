package com.agriServe.advisoryservice.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Utility class for storing uploaded files in a structured directory hierarchy.
 * Files are stored in subdirectories named after the prefix and user ID (e.g., officer_42/)
 */
@Component
@Slf4j
public class FileStorageUtil {

    @Value("${app.file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${app.file.max-file-size:52428800}")
    private long maxFileSize;

    @Value("${app.file.allowed-extensions:pdf,doc,docx,txt,jpg,jpeg,png,xlsx,xls}")
    private String allowedExtensions;

    /**
     * Stores a file in a subdirectory named after the prefix and user ID.
     * Filename format: {title/docType}_{userId}_{timestamp}_{UUID}.{extension}
     * Example: uploads/officer_42/Organic_Farming_42_1715000000_abc123.pdf
     *
     * @param file           the multipart file to store
     * @param prefix         the prefix for the subdirectory (e.g., "officer", "farmer")
     * @param userId         the user ID
     * @param titleOrDocType the title or docType to include in filename
     * @return absolute URI to the stored file
     * @throws IOException if file storage fails
     */
    public String storeFile(MultipartFile file, String prefix, Long userId, String titleOrDocType) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        // Validate file size
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException(
                    String.format("File size exceeds maximum allowed size of %d bytes", maxFileSize));
        }

        // Validate file extension
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !isValidFileExtension(originalFilename)) {
            throw new IllegalArgumentException(
                    String.format("File extension not allowed. Allowed extensions: %s", allowedExtensions));
        }

        try {
            // Create subdirectory path: uploads/prefix_userId/
            String subdirectory = String.format("%s_%d", prefix, userId);
            Path uploadPath = Paths.get(uploadDir, subdirectory).toAbsolutePath().normalize();

            // Create directories if they don't exist
            Files.createDirectories(uploadPath);
            log.info("Directory created or already exists: {}", uploadPath);

            // Generate filename with title/docType + userId + timestamp + UUID
            String fileExtension = getFileExtension(originalFilename);
            String sanitizedTitle = sanitizeFilename(titleOrDocType);
            long timestamp = System.currentTimeMillis();
            String uniqueFileName = String.format("%s_%d_%d_%s.%s",
                    sanitizedTitle, userId, timestamp, UUID.randomUUID(), fileExtension);
            Path filePath = uploadPath.resolve(uniqueFileName);

            // Store the file
            Files.write(filePath, file.getBytes());
            log.info("File stored successfully at: {}", filePath);

            // Return absolute URI
            String absoluteUri = filePath.toString();
            log.info("File URI: {}", absoluteUri);
            return absoluteUri;

        } catch (IOException e) {
            log.error("Failed to store file: {}", e.getMessage(), e);
            throw new IOException("Failed to store file: " + e.getMessage(), e);
        }
    }

    /**
     * Alternative method for backward compatibility - generates UUID-based filename
     *
     * @param file   the multipart file to store
     * @param prefix the prefix for the subdirectory
     * @param userId the user ID
     * @return absolute URI to the stored file
     * @throws IOException if file storage fails
     */
    public String storeFile(MultipartFile file, String prefix, Long userId) throws IOException {
        return storeFile(file, prefix, userId, "file");
    }

    /**
     * Deletes a file by its URI path.
     *
     * @param fileUri the absolute URI of the file
     * @return true if file was deleted, false otherwise
     */
    public boolean deleteFile(String fileUri) {
        if (fileUri == null || fileUri.isEmpty()) {
            log.warn("File URI is null or empty");
            return false;
        }

        try {
            Path filePath = Paths.get(fileUri);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("File deleted: {}", fileUri);
                return true;
            } else {
                log.warn("File not found for deletion: {}", fileUri);
                return false;
            }
        } catch (IOException e) {
            log.error("Failed to delete file at {}: {}", fileUri, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Checks if file exists at the given URI.
     *
     * @param fileUri the absolute URI of the file
     * @return true if file exists, false otherwise
     */
    public boolean fileExists(String fileUri) {
        if (fileUri == null || fileUri.isEmpty()) {
            return false;
        }
        return Files.exists(Paths.get(fileUri));
    }

    /**
     * Validates if the file extension is allowed.
     *
     * @param filename the original filename
     * @return true if extension is allowed, false otherwise
     */
    private boolean isValidFileExtension(String filename) {
        String extension = getFileExtension(filename).toLowerCase();
        String[] extensions = allowedExtensions.split(",");
        for (String ext : extensions) {
            if (ext.trim().equalsIgnoreCase(extension)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Extracts the file extension from a filename.
     *
     * @param filename the original filename
     * @return the file extension without the dot
     */
    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot > 0 && lastDot < filename.length() - 1) {
            return filename.substring(lastDot + 1);
        }
        return "";
    }

    /**
     * Sanitizes a string to be used as a filename.
     * Removes invalid characters and replaces spaces with underscores.
     *
     * @param filename the filename to sanitize
     * @return sanitized filename
     */
    private String sanitizeFilename(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "file";
        }
        // Replace spaces and invalid characters with underscores
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_")
                .replaceAll("_+", "_")
                .toLowerCase();
    }
}

