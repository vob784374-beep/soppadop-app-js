package com.contentapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class DashboardDTO {
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DashboardStats {
        private long totalArticles;
        private long publishedArticles;
        private long draftArticles;
        private long archivedArticles;
        private long totalCategories;
        private long totalTags;
        private long totalUsers;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentActivity {
        private Long id;
        private String title;
        private String status;
        private String authorName;
        private String createdAt;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PopularArticle {
        private Long id;
        private String title;
        private int viewCount;
    }
}