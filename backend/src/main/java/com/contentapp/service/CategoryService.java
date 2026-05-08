package com.contentapp.service;

import com.contentapp.dto.CategoryDTO;
import com.contentapp.dto.CategoryDTO.*;
import com.contentapp.entity.Category;
import com.contentapp.entity.Category.CategoryStatus;
import com.contentapp.exception.ResourceNotFoundException;
import com.contentapp.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {
    
    private final CategoryRepository categoryRepository;
    
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public List<CategoryResponse> getRootCategories() {
        return categoryRepository.findAll().stream()
                .filter(c -> c.getParent() == null)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<CategoryResponse> getCategoriesWithPublishedContent() {
        return categoryRepository.findAll().stream()
                .filter(c -> c.getStatus() == Category.CategoryStatus.PUBLISHED)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<CategoryResponse> getRootCategoriesWithPublishedContent() {
        return categoryRepository.findAll().stream()
                .filter(c -> c.getParent() == null)
                .filter(c -> c.getStatus() == Category.CategoryStatus.PUBLISHED)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        return toResponse(category);
    }
    
    public CategoryResponse getCategoryBySlug(String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        return toResponse(category);
    }
    
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        if (request.getSlug() != null && categoryRepository.existsBySlug(request.getSlug())) {
            throw new RuntimeException("Slug already exists");
        }
        
        Category parent = null;
        if (request.getParentId() != null) {
            parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent category not found"));
        }
        
        CategoryStatus status = CategoryStatus.DRAFT;
        if (request.getStatus() != null) {
            try {
                status = CategoryStatus.valueOf(request.getStatus().toUpperCase());
            } catch (IllegalArgumentException e) {
                // use default
            }
        }
        
        Category category = Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .slug(request.getSlug())
                .icon(request.getIcon())
                .parent(parent)
                .status(status)
                .build();
        
        category = categoryRepository.save(category);
        return toResponse(category);
    }
    
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        
        if (request.getName() != null) {
            category.setName(request.getName());
        }
        if (request.getDescription() != null) {
            category.setDescription(request.getDescription());
        }
        if (request.getSlug() != null) {
            category.setSlug(request.getSlug());
        }
        if (request.getIcon() != null) {
            category.setIcon(request.getIcon());
        }
        if (request.getStatus() != null) {
            try {
                category.setStatus(CategoryStatus.valueOf(request.getStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                // ignore
            }
        }
        
        category = categoryRepository.save(category);
        return toResponse(category);
    }
    
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        categoryRepository.delete(category);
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
                .status(category.getStatus() != null ? category.getStatus().name() : null)
                .build();
    }
}