package com.agriServe.advisoryservice.service.impl;

import com.agriServe.advisoryservice.client.AuditLogClient;
import com.agriServe.advisoryservice.dto.AdvisoryContentResponse;
import com.agriServe.advisoryservice.dto.AdvisoryContentUploadRequest;
import com.agriServe.advisoryservice.entity.AdvisoryContent;
import com.agriServe.advisoryservice.entity.Category;
import com.agriServe.advisoryservice.entity.ContentStatus;
import com.agriServe.advisoryservice.exception.ConflictException;
import com.agriServe.advisoryservice.exception.ResourceNotFoundException;
import com.agriServe.advisoryservice.exception.ValidationException;
import com.agriServe.advisoryservice.mapper.AdvisoryContentMapper;
import com.agriServe.advisoryservice.repository.AdvisoryContentRepository;
import com.agriServe.advisoryservice.service.AdvisoryContentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdvisoryContentServiceImpl implements AdvisoryContentService {

    private final AdvisoryContentRepository contentRepository;
    private final AdvisoryContentMapper contentMapper;
    private final AuditLogClient auditLogClient;


    @Override
    @Transactional
    public AdvisoryContentResponse createContentWithFile(AdvisoryContentUploadRequest request, Long officerUserId) throws IOException {
        log.info("Creating advisory content with file upload by officer ID: {}", officerUserId);
        validateRequiredTitleAndCategory(request.getTitle(), request.getCategory());
        validateUniqueTitleAndCategory(request.getTitle(), request.getCategory(), null);

        MultipartFile file = request.getFile();
        if (file == null || file.isEmpty()) {
            throw new ValidationException("File is required.");
        }

        byte[] fileBytes = file.getBytes();
        String fileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : request.getTitle();
        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";

        AdvisoryContent content = new AdvisoryContent();
        content.setTitle(request.getTitle().trim());
        content.setDescription(request.getDescription());
        content.setCategory(request.getCategory());
        content.setFileData(fileBytes);
        content.setFileName(fileName);
        content.setFileContentType(contentType);
        content.setUploadedBy(officerUserId);
        content.setStatus(request.getStatus() == null ? ContentStatus.ACTIVE : request.getStatus());

        AdvisoryContent saved = contentRepository.save(content);
        log.info("Advisory content created with ID: {}", saved.getContentId());
        auditLogClient.log(officerUserId, "CONTENT_CREATED",
                "AdvisoryContent/" + saved.getContentId(),
                "title=" + saved.getTitle() + ", category=" + saved.getCategory());
        return contentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AdvisoryContentResponse getContentById(Long contentId) {
        AdvisoryContent content = findContentOrThrow(contentId);
        return contentMapper.toResponse(content);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdvisoryContentResponse> getAllContent(ContentStatus status, Category category, Pageable pageable) {
        Page<AdvisoryContent> page;
        if (status != null && category != null) {
            page = contentRepository.findByCategoryAndStatus(category, status, pageable);
        } else if (status != null) {
            page = contentRepository.findByStatus(status, pageable);
        } else if (category != null) {
            page = contentRepository.findByCategory(category, pageable);
        } else {
            page = contentRepository.findAll(pageable);
        }
        return page.map(contentMapper::toResponse);
    }

    @Override
    @Transactional
    public AdvisoryContentResponse updateContentWithFile(Long contentId, AdvisoryContentUploadRequest request) throws IOException {
        log.info("Updating advisory content ID: {}", contentId);
        AdvisoryContent content = findContentOrThrow(contentId);

        boolean fileProvided = request.getFile() != null && !request.getFile().isEmpty();
        boolean hasAnyUpdatableField = fileProvided
                || request.getTitle() != null
                || request.getDescription() != null
                || request.getCategory() != null
                || request.getStatus() != null;
        if (!hasAnyUpdatableField) {
            throw new ValidationException("At least one field (title, description, category, status, or file) must be provided for update.");
        }

        String targetTitle = request.getTitle() != null ? request.getTitle() : content.getTitle();
        Category targetCategory = request.getCategory() != null ? request.getCategory() : content.getCategory();
        validateRequiredTitleAndCategory(targetTitle, targetCategory);
        validateUniqueTitleAndCategory(targetTitle, targetCategory, contentId);

        if (request.getTitle() != null) content.setTitle(request.getTitle().trim());
        if (request.getDescription() != null) content.setDescription(request.getDescription());
        if (request.getCategory() != null) content.setCategory(request.getCategory());
        if (request.getStatus() != null) content.setStatus(request.getStatus());

        if (fileProvided) {
            MultipartFile file = request.getFile();
            content.setFileData(file.getBytes());
            content.setFileName(file.getOriginalFilename() != null ? file.getOriginalFilename() : targetTitle);
            content.setFileContentType(file.getContentType() != null ? file.getContentType() : "application/octet-stream");
        }

        AdvisoryContent updated = contentRepository.save(content);
        auditLogClient.log(content.getUploadedBy(), "CONTENT_UPDATED",
                "AdvisoryContent/" + contentId,
                "title=" + updated.getTitle() + ", fileUpdated=" + fileProvided);
        return contentMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteContent(Long contentId) {
        log.info("Deleting advisory content ID: {}", contentId);
        AdvisoryContent content = findContentOrThrow(contentId);
        contentRepository.delete(content);
        log.info("Advisory content deleted ID: {}", contentId);
        auditLogClient.log(content.getUploadedBy(), "CONTENT_DELETED",
                "AdvisoryContent/" + contentId, null);
    }

    private AdvisoryContent findContentOrThrow(Long contentId) {
        return contentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Advisory content not found with ID: " + contentId));
    }

    private void validateRequiredTitleAndCategory(String title, Category category) {
        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException("Title is required.");
        }
        if (category == null) {
            throw new ValidationException("Category is required.");
        }
    }

    private void validateUniqueTitleAndCategory(String title, Category category, Long currentContentId) {
        String normalizedTitle = title.trim();
        boolean exists = currentContentId == null
                ? contentRepository.existsByTitleIgnoreCaseAndCategory(normalizedTitle, category)
                : contentRepository.existsByTitleIgnoreCaseAndCategoryAndContentIdNot(normalizedTitle, category, currentContentId);

        if (exists) {
            throw new ConflictException("Content already exists for title '" + normalizedTitle + "' and category '" + category + "'.");
        }
    }
}
