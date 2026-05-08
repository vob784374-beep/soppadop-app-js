package com.contentapp.controller.admin;

import com.contentapp.annotation.CrudResource;
import com.contentapp.dto.TagDTO.*;
import com.contentapp.entity.Tag;
import com.contentapp.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/tags")
@RequiredArgsConstructor
@CrudResource("Tag")
public class TagAdminController extends BaseAdminController<Tag, Long, TagResponse, TagRequest, TagRequest, TagService> {

    public TagAdminController(TagService tagService) {
        super(tagService);
    }

    @Override
    protected String getResourceName() {
        return "Tag";
    }
}