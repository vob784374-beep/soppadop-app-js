package com.contentapp.dto;

import com.contentapp.entity.Article.ArticleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.Set;

public class ArticleDTO {
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticleRequest {
        private String title;
        private String content;
        private String summary;
        private String thumbnail;
        private ArticleStatus status;
        private Long categoryId;
        private Set<Long> tagIds;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticleResponse {
        private Long id;
        private String title;
        private String content;
        private String summary;
        private String thumbnail;
        private ArticleStatus status;
        private Integer viewCount;
        private AuthorInfo author;
        private CategoryInfo category;
        private Set<TagInfo> tags;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime publishedAt;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticleListResponse {
        private Long id;
        private String title;
        private String summary;
        private String thumbnail;
        private ArticleStatus status;
        private Integer viewCount;
        private String authorName;
        private String categoryName;
        private LocalDateTime createdAt;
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
}