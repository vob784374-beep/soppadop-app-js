package com.contentapp.controller;

import com.contentapp.dto.ApiResponse;
import com.contentapp.dto.TagDTO.*;
import com.contentapp.service.TagPublicService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {
    
    private final TagPublicService tagPublicService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<TagResponse>>> getAllTags() {
        List<TagResponse> tags = tagPublicService.getAllTags();
        return ResponseEntity.ok(ApiResponse.success(tags));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TagResponse>> getTagById(@PathVariable Long id) {
        TagResponse tag = tagPublicService.getTagById(id);
        return ResponseEntity.ok(ApiResponse.success(tag));
    }
    
    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<TagResponse>> getTagBySlug(@PathVariable String slug) {
        TagResponse tag = tagPublicService.getTagBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(tag));
    }
}