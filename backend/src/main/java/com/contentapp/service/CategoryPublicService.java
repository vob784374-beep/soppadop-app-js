package com.contentapp.service;

import com.contentapp.dto.CategoryDTO.*;
import com.contentapp.entity.Category;
import com.contentapp.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryPublicService {

    private final CategoryRepository categoryRepository;

    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .filter(c -> c.getStatus() == Category.CategoryStatus.PUBLISHED)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<CategoryResponse> getRootCategories() {
        return categoryRepository.findAll().stream()
                .filter(c -> c.getParent() == null)
                .filter(c -> c.getStatus() == Category.CategoryStatus.PUBLISHED)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public CategoryResponse getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .filter(c -> c.getStatus() == Category.CategoryStatus.PUBLISHED)
                .map(this::toResponse)
                .orElseThrow(() -> new RuntimeException("Category not found"));
    }

    public CategoryResponse getCategoryBySlug(String slug) {
        return categoryRepository.findBySlug(slug)
                .filter(c -> c.getStatus() == Category.CategoryStatus.PUBLISHED)
                .map(this::toResponse)
                .orElseThrow(() -> new RuntimeException("Category not found"));
    }

    private CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .slug(category.getSlug())
                .icon(category.getIcon())
                .parentId(category.getParent() != null ? category.getParent().getId() : null)
                .parentName(category.getParent() != null ? category.getParent().getName() : null)
                .build();
    }
}