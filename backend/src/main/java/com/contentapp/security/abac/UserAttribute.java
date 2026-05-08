package com.contentapp.security.abac;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class UserAttribute {
    private Long userId;
    private String username;
    private String email;
    private String fullName;
    private java.util.Set<String> roles;
    private java.util.Set<String> permissions;
    private Map<String, Object> customAttributes;
    private boolean isOwner;
    private boolean isAdmin;
    private boolean isEditor;
}