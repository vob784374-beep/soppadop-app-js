package com.contentapp.service;

import com.contentapp.dto.TagDTO.*;
import com.contentapp.entity.Tag;
import com.contentapp.mapper.TagMapper;
import com.contentapp.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TagService extends GenericServiceImpl<Tag, Long, TagResponse, TagRequest, TagRequest, TagMapper, TagRepository> {
    
    public TagResponse getTagBySlug(String slug) {
        return repository.findBySlug(slug)
                .map(mapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Tag not found"));
    }
    
    public boolean existsBySlug(String slug) {
        return repository.existsBySlug(slug);
    }
}