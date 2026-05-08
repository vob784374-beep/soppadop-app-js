package com.contentapp.service;

import com.contentapp.dto.TagDTO.*;
import com.contentapp.entity.Tag;
import com.contentapp.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagPublicService {

    private final TagRepository tagRepository;

    public List<TagResponse> getAllTags() {
        return tagRepository.findAll().stream()
                .filter(t -> t.getStatus() == Tag.TagStatus.PUBLISHED)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public TagResponse getTagById(Long id) {
        return tagRepository.findById(id)
                .filter(t -> t.getStatus() == Tag.TagStatus.PUBLISHED)
                .map(this::toResponse)
                .orElseThrow(() -> new RuntimeException("Tag not found"));
    }

    public TagResponse getTagBySlug(String slug) {
        return tagRepository.findBySlug(slug)
                .filter(t -> t.getStatus() == Tag.TagStatus.PUBLISHED)
                .map(this::toResponse)
                .orElseThrow(() -> new RuntimeException("Tag not found"));
    }

    private TagResponse toResponse(Tag tag) {
        return TagResponse.builder()
                .id(tag.getId())
                .name(tag.getName())
                .slug(tag.getSlug())
                .description(tag.getDescription())
                .status(tag.getStatus() != null ? tag.getStatus().name() : null)
                .build();
    }
}