package com.contentapp.repository;

import com.contentapp.entity.Content;
import com.contentapp.entity.Content.ContentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ContentRepository extends JpaRepository<Content, Long> {
    
    Optional<Content> findBySlugAndStatus(String slug, ContentStatus status);
    
    Page<Content> findByStatus(ContentStatus status, Pageable pageable);
    
    Page<Content> findBySlugAndStatus(String slug, ContentStatus status, Pageable pageable);

    Page<Content> findByContentTypeAndStatus(String contentType, ContentStatus status, Pageable pageable);
    
    Page<Content> findByContentTypeAndStatusAndCategoryId(String contentType, ContentStatus status, Long categoryId, Pageable pageable);
    
    Page<Content> findByContentTypeAndStatusAndCategorySlug(String contentType, ContentStatus status, String categorySlug, Pageable pageable);
    
    Optional<Content> findByIdAndStatus(Long id, ContentStatus status);
}