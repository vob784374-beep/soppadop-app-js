package com.contentapp.service;

import com.contentapp.dto.DashboardDTO.*;
import com.contentapp.entity.Article;
import com.contentapp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {
    
    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    
    public DashboardStats getStats() {
        long totalArticles = articleRepository.count();
        long publishedArticles = articleRepository.countByContentStatus(com.contentapp.entity.Content.ContentStatus.PUBLISHED);
        long draftArticles = articleRepository.countByContentStatus(com.contentapp.entity.Content.ContentStatus.DRAFT);
        long archivedArticles = articleRepository.countByContentStatus(com.contentapp.entity.Content.ContentStatus.ARCHIVED);
        long totalCategories = categoryRepository.count();
        long totalTags = tagRepository.count();
        long totalUsers = userRepository.count();
        
        return DashboardStats.builder()
                .totalArticles(totalArticles)
                .publishedArticles(publishedArticles)
                .draftArticles(draftArticles)
                .archivedArticles(archivedArticles)
                .totalCategories(totalCategories)
                .totalTags(totalTags)
                .totalUsers(totalUsers)
                .build();
    }
    
    public List<RecentActivity> getRecentActivity() {
        return articleRepository.findLatestPublished(PageRequest.of(0, 10))
                .stream()
                .map(article -> RecentActivity.builder()
                        .id(article.getId())
                        .title(article.getContent().getTitle())
                        .status(article.getContent().getStatus().name())
                        .authorName(article.getAuthor().getFullName() != null ? 
                                article.getAuthor().getFullName() : article.getAuthor().getUsername())
                        .createdAt(article.getCreatedAt().toString())
                        .build())
                .collect(Collectors.toList());
    }
    
    public List<PopularArticle> getPopularArticles() {
        return articleRepository.findTopByViewCount(PageRequest.of(0, 5))
                .stream()
                .map(article -> PopularArticle.builder()
                        .id(article.getId())
                        .title(article.getContent().getTitle())
                        .viewCount(article.getViewCount())
                        .build())
                .collect(Collectors.toList());
    }
}