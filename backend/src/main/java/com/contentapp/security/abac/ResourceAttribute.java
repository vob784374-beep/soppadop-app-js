package com.contentapp.security.abac;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class ResourceAttribute {
    private String resourceType;
    private Long resourceId;
    private Long ownerId;
    private String ownerUsername;
    private String status;
    private Map<String, Object> customAttributes;
    private boolean isPublished;
}