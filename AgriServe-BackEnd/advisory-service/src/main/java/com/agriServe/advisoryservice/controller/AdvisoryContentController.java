package com.agriServe.advisoryservice.controller;

import com.agriServe.advisoryservice.dto.AdvisoryContentResponse;
import com.agriServe.advisoryservice.dto.AdvisoryContentUploadRequest;
import com.agriServe.advisoryservice.dto.ApiResponse;
import com.agriServe.advisoryservice.entity.AdvisoryContent;
import com.agriServe.advisoryservice.entity.Category;
import com.agriServe.advisoryservice.entity.ContentStatus;
import com.agriServe.advisoryservice.exception.ResourceNotFoundException;
import com.agriServe.advisoryservice.exception.ValidationException;
import com.agriServe.advisoryservice.repository.AdvisoryContentRepository;
import com.agriServe.advisoryservice.service.AdvisoryContentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;


@RestController
@RequestMapping("/api/advisory/content")
@RequiredArgsConstructor
@Slf4j
public class AdvisoryContentController {

    private final AdvisoryContentService contentService;
    private final AdvisoryContentRepository contentRepository;

    /**
     * POST /api/v1/advisory/content/upload
     * OFFICER only — creates new advisory content by uploading a file.
     * Accepts multipart/form-data with fields: title, description, category, file, status (optional)
     */
    @PostMapping("/upload")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<ApiResponse<AdvisoryContentResponse>> uploadContent(
            @RequestParam(name = "title") String title,
            @RequestParam(name = "description", required = false) String description,
            @RequestParam(name = "category") Category category,
            @RequestParam(name = "file") MultipartFile file,
            @RequestParam(name = "status", required = false) ContentStatus status,
            HttpServletRequest httpRequest) throws IOException {

        Long officerUserId = getRequiredUserId(httpRequest);
        log.info("File upload request received for officer ID: {}, file: {}", officerUserId, file.getOriginalFilename());

        AdvisoryContentUploadRequest uploadRequest = new AdvisoryContentUploadRequest();
        uploadRequest.setTitle(title);
        uploadRequest.setDescription(description);
        uploadRequest.setCategory(category);
        uploadRequest.setFile(file);
        uploadRequest.setStatus(status);

        AdvisoryContentResponse response = contentService.createContentWithFile(uploadRequest, officerUserId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Advisory content uploaded successfully."));
    }

    /**
     * GET /api/v1/advisory/content/{contentId}
     * All authenticated roles may browse content.
     */
    @GetMapping("/{contentId}")
    @PreAuthorize("hasAnyRole('FARMER','OFFICER','MANAGER','ADMIN','COMPLIANCE','AUDITOR')")
    public ResponseEntity<ApiResponse<AdvisoryContentResponse>> getContentById(
            @PathVariable Long contentId) {

        AdvisoryContentResponse response = contentService.getContentById(contentId);
        return ResponseEntity.ok(ApiResponse.success(response, "Advisory content retrieved."));
    }

    /**
     * GET /api/v1/advisory/content?status=&category=&page=&size=&sort=
     * All authenticated roles.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('FARMER','OFFICER','MANAGER','ADMIN','COMPLIANCE','AUDITOR')")
    public ResponseEntity<ApiResponse<Page<AdvisoryContentResponse>>> getAllContent(
            @RequestParam(required = false) ContentStatus status,
            @RequestParam(required = false) Category category,
            @PageableDefault(size = 20, sort = "uploadedDate", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<AdvisoryContentResponse> result = contentService.getAllContent(status, category, pageable);
        return ResponseEntity.ok(ApiResponse.success(result, "Advisory content list retrieved."));
    }


    /**
     * PUT /api/v1/advisory/content/{contentId}/upload
     * OFFICER, MANAGER, ADMIN only.
     * Multipart update endpoint for changing uploaded file (and optional metadata fields).
     */
    @PutMapping(value = "/{contentId}/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('OFFICER','MANAGER','ADMIN')")
    public ResponseEntity<ApiResponse<AdvisoryContentResponse>> updateContentWithFile(
            @PathVariable Long contentId,
            @RequestParam(name = "file", required = false) MultipartFile file,
            @RequestParam(name = "title", required = false) String title,
            @RequestParam(name = "description", required = false) String description,
            @RequestParam(name = "category", required = false) Category category,
            @RequestParam(name = "status", required = false) ContentStatus status) throws IOException {

        AdvisoryContentUploadRequest request = new AdvisoryContentUploadRequest();
        request.setFile(file);
        request.setTitle(title);
        request.setDescription(description);
        request.setCategory(category);
        request.setStatus(status);

        AdvisoryContentResponse response = contentService.updateContentWithFile(contentId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Advisory content file updated successfully."));
    }

    /**
     * DELETE /api/v1/advisory/content/{contentId}
     * OFFICER, MANAGER, ADMIN only.
     */
    @DeleteMapping("/{contentId}")
    @PreAuthorize("hasAnyRole('OFFICER','MANAGER','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteContent(@PathVariable Long contentId) {
        contentService.deleteContent(contentId);
        return ResponseEntity.ok(ApiResponse.success(null, "Advisory content deleted."));
    }

    /**
     * GET /api/advisory/content/{contentId}/view
     * Serves the raw file bytes so the browser can open/download it.
     */
    @GetMapping("/{contentId}/view")
    @PreAuthorize("hasAnyRole('FARMER','OFFICER','MANAGER','ADMIN','COMPLIANCE','AUDITOR')")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public ResponseEntity<byte[]> viewContent(@PathVariable Long contentId) {
        AdvisoryContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Advisory content not found with ID: " + contentId));

        if (content.getFileData() == null) {
            return ResponseEntity.notFound().build();
        }

        String contentType = content.getFileContentType() != null
                ? content.getFileContentType() : "application/octet-stream";
        String fileName = content.getFileName() != null ? content.getFileName() : "content";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .body(content.getFileData());
    }

    private Long getRequiredUserId(HttpServletRequest httpRequest) {
        Object userIdAttr = httpRequest.getAttribute("userId");
        if (!(userIdAttr instanceof Long userId)) {
            throw new ValidationException("Authenticated userId is missing from request context.");
        }
        return userId;
    }
}
