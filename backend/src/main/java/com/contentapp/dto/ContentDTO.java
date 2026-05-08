package com.contentapp.dto;

import com.contentapp.entity.Content;
import com.contentapp.entity.Content.ContentStatus;
import com.contentapp.entity.User;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

public class ContentDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContentResponse {
        private Long id;
        private String slug;
        private String title;
        private String body;
        private String summary;
        private String thumbnail;
        private String contentType;
        private String status;
        private Integer viewCount;
        private AuthorInfo author;
        private CategoryInfo category;
        private Set<TagInfo> tags;
        private String createdAt;
        private String updatedAt;
        private String publishedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContentListResponse {
        private Long id;
        private String slug;
        private String title;
        private String summary;
        private String thumbnail;
        private String status;
        private Integer viewCount;
        private String authorName;
        private String categoryName;
        private String createdAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContentRequest {
        private String slug;
        private String title;
        private String body;
        private String summary;
        private String thumbnail;
        private String contentType;
        private String status;
        private Long categoryId;
        private Set<Long> tagIds;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthorInfo {
        private Long id;
        private String username;
        private String fullName;
        private String avatar;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryInfo {
        private Long id;
        private String name;
        private String slug;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TagInfo {
        private Long id;
        private String name;
        private String slug;
    }

    public static ContentResponse toResponse(Content content) {
        return ContentResponse.builder()
                .id(content.getId())
                .slug(content.getSlug())
                .title(content.getTitle())
                .body(content.getBody())
                .summary(content.getSummary())
                .thumbnail(content.getThumbnail())
                .status(content.getStatus().name())
                .viewCount(content.getViewCount())
                .author(toAuthorInfo(content.getAuthor()))
                .category(content.getCategory() != null ? toCategoryInfo(content.getCategory()) : null)
                .tags(content.getTags().stream().map(ContentDTO::toTagInfo).collect(Collectors.toSet()))
                .createdAt(content.getCreatedAt() != null ? content.getCreatedAt().toString() : null)
                .updatedAt(content.getUpdatedAt() != null ? content.getUpdatedAt().toString() : null)
                .publishedAt(content.getPublishedAt() != null ? content.getPublishedAt().toString() : null)
                .build();
    }

    public static ContentListResponse toListResponse(Content content) {
        return ContentListResponse.builder()
                .id(content.getId())
                .slug(content.getSlug())
                .title(content.getTitle())
                .summary(content.getSummary())
                .thumbnail(content.getThumbnail())
                .status(content.getStatus().name())
                .viewCount(content.getViewCount())
                .authorName(content.getAuthor() != null ? content.getAuthor().getFullName() : null)
                .categoryName(content.getCategory() != null ? content.getCategory().getName() : null)
                .createdAt(content.getCreatedAt() != null ? content.getCreatedAt().toString() : null)
                .build();
    }

    public static AuthorInfo toAuthorInfo(User user) {
        return AuthorInfo.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .avatar(user.getAvatar())
                .build();
    }

    public static CategoryInfo toCategoryInfo(com.contentapp.entity.Category category) {
        return CategoryInfo.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .build();
    }

    public static TagInfo toTagInfo(com.contentapp.entity.Tag tag) {
        return TagInfo.builder()
                .id(tag.getId())
                .name(tag.getName())
                .slug(tag.getSlug())
                .build();
    }
}