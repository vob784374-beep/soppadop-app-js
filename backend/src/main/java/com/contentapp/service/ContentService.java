package com.contentapp.service;

import com.contentapp.dto.ContentDTO.*;
import com.contentapp.entity.Category;
import com.contentapp.entity.Content;
import com.contentapp.entity.Content.ContentStatus;
import com.contentapp.entity.Tag;
import com.contentapp.entity.User;
import com.contentapp.exception.ResourceNotFoundException;
import com.contentapp.repository.CategoryRepository;
import com.contentapp.repository.ContentRepository;
import com.contentapp.repository.TagRepository;
import com.contentapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContentService {

    private final ContentRepository contentRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    public Page<ContentListResponse> getAllContent(Pageable pageable) {
        Page<Content> contents = contentRepository.findAll(pageable);
        return contents.map(ContentDTO::toListResponse);
    }

    public Page<ContentListResponse> getPublishedContent(String contentType, Pageable pageable) {
        Page<Content> contents = contentRepository.findByContentTypeAndStatus(contentType, ContentStatus.PUBLISHED, pageable);
        return contents.map(ContentDTO::toListResponse);
    }

    public Page<ContentListResponse> getPublishedContentByCategory(String contentType, Long categoryId, Pageable pageable) {
        Page<Content> contents = contentRepository.findByContentTypeAndStatusAndCategoryId(contentType, ContentStatus.PUBLISHED, categoryId, pageable);
        return contents.map(ContentDTO::toListResponse);
    }

    public Page<ContentListResponse> getPublishedContentByCategorySlug(String contentType, String categorySlug, Pageable pageable) {
        Page<Content> contents = contentRepository.findByContentTypeAndStatusAndCategorySlug(contentType, ContentStatus.PUBLISHED, categorySlug, pageable);
        return contents.map(ContentDTO::toListResponse);
    }

    public ContentResponse getContentById(Long id) {
        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found with id: " + id));
        return toResponse(content);
    }

    public ContentResponse getPublishedContentById(String contentType, String slug, Long id) {
        Content content = contentRepository.findByIdAndStatus(id, ContentStatus.PUBLISHED)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found with id: " + id));
        
        if (!content.getSlug().equals(slug) || !content.getContentType().equals(contentType)) {
            throw new ResourceNotFoundException("Content not found");
        }
        
        content.setViewCount(content.getViewCount() + 1);
        contentRepository.save(content);
        
        return toResponse(content);
    }

    @Transactional
    public ContentResponse createContent(ContentRequest request, Long userId) {
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Content content = Content.builder()
                .slug(request.getSlug())
                .title(request.getTitle())
                .body(request.getBody())
                .summary(request.getSummary())
                .thumbnail(request.getThumbnail())
                .contentType(request.getContentType() != null ? request.getContentType() : Content.TYPE_ARTICLE)
                .status(request.getStatus() != null ? ContentStatus.valueOf(request.getStatus()) : ContentStatus.DRAFT)
                .author(author)
                .build();

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));
            content.setCategory(category);
        }

        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            Set<Tag> tags = tagRepository.findAllById(request.getTagIds()).stream()
                    .collect(Collectors.toSet());
            content.setTags(tags);
        }

        Content saved = contentRepository.save(content);
        return toResponse(saved);
    }

    @Transactional
    public ContentResponse updateContent(Long id, ContentRequest request) {
        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found with id: " + id));

        if (request.getTitle() != null) {
            content.setTitle(request.getTitle());
        }
        if (request.getBody() != null) {
            content.setBody(request.getBody());
        }
        if (request.getSummary() != null) {
            content.setSummary(request.getSummary());
        }
        if (request.getThumbnail() != null) {
            content.setThumbnail(request.getThumbnail());
        }
        if (request.getStatus() != null) {
            content.setStatus(ContentStatus.valueOf(request.getStatus()));
            if (content.getStatus() == ContentStatus.PUBLISHED && content.getPublishedAt() == null) {
                content.setPublishedAt(LocalDateTime.now());
            }
        }
        if (request.getSlug() != null) {
            content.setSlug(request.getSlug());
        }
        if (request.getContentType() != null) {
            content.setContentType(request.getContentType());
        }

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));
            content.setCategory(category);
        }

        if (request.getTagIds() != null) {
            Set<Tag> tags = tagRepository.findAllById(request.getTagIds()).stream()
                    .collect(Collectors.toSet());
            content.setTags(tags);
        }

        Content saved = contentRepository.save(content);
        return toResponse(saved);
    }

    @Transactional
    public void deleteContent(Long id) {
        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found with id: " + id));
        contentRepository.delete(content);
    }

    private ContentResponse toResponse(Content content) {
        return ContentResponse.builder()
                .id(content.getId())
                .slug(content.getSlug())
                .title(content.getTitle())
                .body(content.getBody())
                .summary(content.getSummary())
                .thumbnail(content.getThumbnail())
                .contentType(content.getContentType())
                .status(content.getStatus().name())
                .viewCount(content.getViewCount())
                .author(content.getAuthor() != null ? 
                        ContentDTO.toAuthorInfo(content.getAuthor()) : null)
                .category(content.getCategory() != null ?
                        ContentDTO.toCategoryInfo(content.getCategory()) : null)
                .tags(content.getTags().stream().map(ContentDTO::toTagInfo).collect(Collectors.toSet()))
                .createdAt(content.getCreatedAt() != null ? content.getCreatedAt().toString() : null)
                .updatedAt(content.getUpdatedAt() != null ? content.getUpdatedAt().toString() : null)
                .publishedAt(content.getPublishedAt() != null ? content.getPublishedAt().toString() : null)
                .build();
    }
}