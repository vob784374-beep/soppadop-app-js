package com.contentapp.mapper;

import com.contentapp.dto.TagDTO.*;
import com.contentapp.entity.Tag;
import org.springframework.stereotype.Component;

@Component
public class TagMapper implements GenericMapper<Tag, TagResponse, TagRequest, TagRequest> {

    @Override
    public TagResponse toResponse(Tag entity) {
        return TagResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .slug(entity.getSlug())
                .description(entity.getDescription())
                .status(entity.getStatus() != null ? entity.getStatus().name() : null)
                .build();
    }

    @Override
    public Tag fromCreateRequest(TagRequest request) {
        Tag.TagStatus status = Tag.TagStatus.DRAFT;
        if (request.getStatus() != null) {
            try {
                status = Tag.TagStatus.valueOf(request.getStatus().toUpperCase());
            } catch (IllegalArgumentException e) {
                // use default
            }
        }
        return Tag.builder()
                .name(request.getName())
                .slug(request.getSlug())
                .description(request.getDescription())
                .status(status)
                .build();
    }

    @Override
    public Tag fromUpdateRequest(Tag entity, TagRequest request) {
        if (request.getName() != null) {
            entity.setName(request.getName());
        }
        if (request.getSlug() != null) {
            entity.setSlug(request.getSlug());
        }
        if (request.getDescription() != null) {
            entity.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            try {
                entity.setStatus(Tag.TagStatus.valueOf(request.getStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                // ignore
            }
        }
        return entity;
    }
}