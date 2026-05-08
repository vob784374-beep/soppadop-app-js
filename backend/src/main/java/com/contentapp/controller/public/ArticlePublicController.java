package com.contentapp.controller.pub;

import com.contentapp.dto.ApiResponse;
import com.contentapp.dto.ArticleDTO.*;
import com.contentapp.service.ArticlePublicService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticlePublicController {
    
    private final ArticlePublicService articlePublicService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ArticleListResponse>>> getPublishedArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ArticleListResponse> articles = articlePublicService.getPublishedArticles(pageable);
        return ResponseEntity.ok(ApiResponse.success(articles));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ArticleResponse>> getArticleById(@PathVariable Long id) {
        ArticleResponse article = articlePublicService.getPublishedArticleById(id);
        return ResponseEntity.ok(ApiResponse.success(article));
    }
    
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<Page<ArticleListResponse>>> getPublishedArticlesByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ArticleListResponse> articles = articlePublicService.getPublishedArticlesByCategory(categoryId, pageable);
        return ResponseEntity.ok(ApiResponse.success(articles));
    }

    @GetMapping("/category/{slug}")
    public ResponseEntity<ApiResponse<Page<ArticleListResponse>>> getPublishedArticlesByCategorySlug(
            @PathVariable String slug,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ArticleListResponse> articles = articlePublicService.getPublishedArticlesByCategorySlug(slug, pageable);
        return ResponseEntity.ok(ApiResponse.success(articles));
    }
}