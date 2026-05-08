package com.contentapp.service;

import com.contentapp.dto.ArticleDTO.*;
import com.contentapp.dto.ContentDTO.*;
import com.contentapp.entity.Article;
import com.contentapp.entity.Article.ArticleStatus;
import com.contentapp.entity.Content;
import com.contentapp.entity.User;
import com.contentapp.exception.ResourceNotFoundException;
import com.contentapp.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ArticleService {
    
    private final ArticleRepository articleRepository;
    private final ContentService contentService;
    
    public Page<ArticleListResponse> getAllArticles(Pageable pageable) {
        return contentService.getAllContent(pageable).map(this::toArticleListResponse);
    }
    
    public Page<ArticleListResponse> getArticlesByStatus(ArticleStatus status, Pageable pageable) {
        return contentService.getPublishedContent(Content.TYPE_ARTICLE, pageable).map(this::toArticleListResponse);
    }
    
    public ArticleResponse getArticleById(Long id) {
        ContentResponse content = contentService.getContentById(id);
        return toArticleResponse(content);
    }
    
    public ArticleResponse getPublishedArticleById(Long id) {
        ContentResponse content = contentService.getPublishedContentById(Content.TYPE_ARTICLE, null, id);
        return toArticleResponse(content);
    }
    
    @Transactional
    public ArticleResponse createArticle(ArticleRequest request, Long authorId) {
        ContentRequest contentRequest = ContentRequest.builder()
                .slug(generateSlug(request.getTitle()))
                .title(request.getTitle())
                .body(request.getContent())
                .summary(request.getSummary())
                .thumbnail(request.getThumbnail())
                .contentType(Content.TYPE_ARTICLE)
                .status(request.getStatus() != null ? request.getStatus().name() : ArticleStatus.DRAFT.name())
                .categoryId(request.getCategoryId())
                .tagIds(request.getTagIds())
                .build();
        
        ContentResponse content = contentService.createContent(contentRequest, authorId);
        
        Article article = Article.builder()
                .content(Content.builder().id(content.getId()).build())
                .status(ArticleStatus.valueOf(content.getStatus()))
                .viewCount(0)
                .author(User.builder().id(authorId).build())
                .build();
        
        if (article.getStatus() == ArticleStatus.PUBLISHED) {
            article.setPublishedAt(LocalDateTime.now());
        }
        
        article = articleRepository.save(article);
        return toArticleResponse(content);
    }
    
    @Transactional
    public ArticleResponse updateArticle(Long id, ArticleRequest request) {
        ContentRequest contentRequest = ContentRequest.builder()
                .title(request.getTitle())
                .body(request.getContent())
                .summary(request.getSummary())
                .thumbnail(request.getThumbnail())
                .status(request.getStatus() != null ? request.getStatus().name() : null)
                .categoryId(request.getCategoryId())
                .tagIds(request.getTagIds())
                .build();
        
        ContentResponse content = contentService.updateContent(id, contentRequest);
        
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));
        
        if (request.getStatus() != null) {
            ArticleStatus newStatus = ArticleStatus.valueOf(request.getStatus());
            article.setStatus(newStatus);
            if (newStatus == ArticleStatus.PUBLISHED && article.getPublishedAt() == null) {
                article.setPublishedAt(LocalDateTime.now());
            }
        }
        
        article = articleRepository.save(article);
        return toArticleResponse(content);
    }
    
    @Transactional
    public void deleteArticle(Long id) {
        contentService.deleteContent(id);
    }
    
    public Page<ArticleListResponse> getPublishedArticles(Pageable pageable) {
        return contentService.getPublishedContent(Content.TYPE_ARTICLE, pageable).map(this::toArticleListResponse);
    }
    
    public Page<ArticleListResponse> getPublishedArticlesByCategory(Long categoryId, Pageable pageable) {
        return contentService.getPublishedContentByCategory(Content.TYPE_ARTICLE, categoryId, pageable).map(this::toArticleListResponse);
    }

    public Page<ArticleListResponse> getPublishedArticlesByCategorySlug(String categorySlug, Pageable pageable) {
        return contentService.getPublishedContentByCategorySlug(Content.TYPE_ARTICLE, categorySlug, pageable).map(this::toArticleListResponse);
    }

    public Page<ArticleListResponse> getPublishedArticlesByTag(Long tagId, Pageable pageable) {
        return contentService.getPublishedContentByTag(Content.TYPE_ARTICLE, tagId, pageable).map(this::toArticleListResponse);
    }
    
    private String generateSlug(String title) {
        if (title == null) return null;
        return title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .trim();
    }
    
    private ArticleResponse toArticleResponse(ContentResponse content) {
        return ArticleResponse.builder()
                .id(content.getId())
                .title(content.getTitle())
                .content(content.getBody())
                .summary(content.getSummary())
                .thumbnail(content.getThumbnail())
                .status(ArticleStatus.valueOf(content.getStatus()))
                .viewCount(content.getViewCount())
                .author(content.getAuthor())
                .category(content.getCategory())
                .tags(content.getTags())
                .createdAt(content.getCreatedAt())
                .updatedAt(content.getUpdatedAt())
                .publishedAt(content.getPublishedAt())
                .build();
    }
    
    private ArticleListResponse toArticleListResponse(ContentListResponse content) {
        return ArticleListResponse.builder()
                .id(content.getId())
                .title(content.getTitle())
                .summary(content.getSummary())
                .thumbnail(content.getThumbnail())
                .status(ArticleStatus.valueOf(content.getStatus()))
                .viewCount(content.getViewCount())
                .authorName(content.getAuthorName())
                .categoryName(content.getCategoryName())
                .createdAt(content.getCreatedAt())
                .build();
    }
}