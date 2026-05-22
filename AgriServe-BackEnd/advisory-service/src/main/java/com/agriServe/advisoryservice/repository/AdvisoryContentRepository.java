package com.agriServe.advisoryservice.repository;

import com.agriServe.advisoryservice.entity.AdvisoryContent;
import com.agriServe.advisoryservice.entity.Category;
import com.agriServe.advisoryservice.entity.ContentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdvisoryContentRepository extends JpaRepository<AdvisoryContent, Long> {

    Page<AdvisoryContent> findByStatus(ContentStatus status, Pageable pageable);

    Page<AdvisoryContent> findByCategory(Category category, Pageable pageable);

    Page<AdvisoryContent> findByCategoryAndStatus(Category category, ContentStatus status, Pageable pageable);

    List<AdvisoryContent> findByUploadedBy(Long uploadedBy);

    boolean existsByTitleIgnoreCaseAndCategory(String title, Category category);

    boolean existsByTitleIgnoreCaseAndCategoryAndContentIdNot(String title, Category category, Long contentId);


}
