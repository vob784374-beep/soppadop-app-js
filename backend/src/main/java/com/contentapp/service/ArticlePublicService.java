package com.contentapp.service;

import com.contentapp.dto.ArticleDTO.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ArticlePublicService {

    private final ArticleService articleService;

    public Page<ArticleListResponse> getPublishedArticles(Pageable pageable) {
        return articleService.getPublishedArticles(pageable);
    }

    public ArticleResponse getPublishedArticleById(Long id) {
        return articleService.getPublishedArticleById(id);
    }

    public Page<ArticleListResponse> getPublishedArticlesByCategory(Long categoryId, Pageable pageable) {
        return articleService.getPublishedArticlesByCategory(categoryId, pageable);
    }

    public Page<ArticleListResponse> getPublishedArticlesByCategorySlug(String categorySlug, Pageable pageable) {
        return articleService.getPublishedArticlesByCategorySlug(categorySlug, pageable);
    }
}