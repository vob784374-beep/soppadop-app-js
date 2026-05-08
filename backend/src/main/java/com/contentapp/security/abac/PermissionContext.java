package com.contentapp.security.abac;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PermissionContext {
    private String action;
    private String resource;
    private UserAttribute user;
    private ResourceAttribute resourceAttr;
    private Object additionalData;

    public static PermissionContext of(String action, String resource) {
        return PermissionContext.builder()
                .action(action)
                .resource(resource)
                .build();
    }
}