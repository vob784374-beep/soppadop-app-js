package com.contentapp.mapper;

import com.contentapp.dto.CategoryDTO.*;
import com.contentapp.entity.Category;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class CategoryMapper implements GenericMapper<Category, CategoryResponse, CategoryRequest, CategoryRequest> {

    @Override
    public CategoryResponse toResponse(Category entity) {
        return CategoryResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .slug(entity.getSlug())
                .icon(entity.getIcon())
                .parentId(entity.getParent() != null ? entity.getParent().getId() : null)
                .parentName(entity.getParent() != null ? entity.getParent().getName() : null)
                .status(entity.getStatus() != null ? entity.getStatus().name() : null)
                .build();
    }

    @Override
    public Category fromCreateRequest(CategoryRequest request) {
        return Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .slug(request.getSlug())
                .icon(request.getIcon())
                .build();
    }

    @Override
    public Category fromUpdateRequest(Category entity, CategoryRequest request) {
        if (request.getName() != null) {
            entity.setName(request.getName());
        }
        if (request.getDescription() != null) {
            entity.setDescription(request.getDescription());
        }
        if (request.getSlug() != null) {
            entity.setSlug(request.getSlug());
        }
        if (request.getIcon() != null) {
            entity.setIcon(request.getIcon());
        }
        return entity;
    }
}