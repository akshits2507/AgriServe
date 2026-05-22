package com.agriServe.advisoryservice.service;

import com.agriServe.advisoryservice.dto.AdvisoryContentResponse;
import com.agriServe.advisoryservice.dto.AdvisoryContentUploadRequest;
import com.agriServe.advisoryservice.entity.Category;
import com.agriServe.advisoryservice.entity.ContentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.IOException;

public interface AdvisoryContentService {

    AdvisoryContentResponse createContentWithFile(AdvisoryContentUploadRequest request, Long officerUserId) throws IOException;

    AdvisoryContentResponse getContentById(Long contentId);

    Page<AdvisoryContentResponse> getAllContent(ContentStatus status, Category category, Pageable pageable);

    AdvisoryContentResponse updateContentWithFile(Long contentId, AdvisoryContentUploadRequest request) throws IOException;

    void deleteContent(Long contentId);
}
