package com.contentapp.controller.admin;

import com.contentapp.dto.ApiResponse;
import com.contentapp.dto.ArticleDTO.*;
import com.contentapp.entity.Content.ContentStatus;
import com.contentapp.security.CustomUserDetails;
import com.contentapp.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/articles")
@RequiredArgsConstructor
public class ArticleAdminController {
    
    private final ArticleService articleService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ArticleListResponse>>> getAllArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<ArticleListResponse> articles = articleService.getAllArticles(pageable);
        return ResponseEntity.ok(ApiResponse.success(articles));
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<Page<ArticleListResponse>>> getArticlesByStatus(
            @PathVariable ContentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ArticleListResponse> articles = articleService.getArticlesByStatus(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(articles));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ArticleResponse>> getArticleById(@PathVariable Long id) {
        ArticleResponse article = articleService.getArticleById(id);
        return ResponseEntity.ok(ApiResponse.success(article));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<ArticleResponse>> createArticle(
            @RequestBody ArticleRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ArticleResponse article = articleService.createArticle(request, userDetails.getUser().getId());
        return ResponseEntity.ok(ApiResponse.success("Article created successfully", article));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ArticleResponse>> updateArticle(
            @PathVariable Long id,
            @RequestBody ArticleRequest request
    ) {
        ArticleResponse article = articleService.updateArticle(id, request);
        return ResponseEntity.ok(ApiResponse.success("Article updated successfully", article));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteArticle(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return ResponseEntity.ok(ApiResponse.success("Article deleted successfully", null));
    }
}