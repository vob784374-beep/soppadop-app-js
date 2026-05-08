package com.contentapp.security;

import com.contentapp.entity.Permission;
import com.contentapp.entity.ResourceOwnership;
import com.contentapp.entity.Role;
import com.contentapp.entity.User;
import com.contentapp.repository.PermissionRepository;
import com.contentapp.repository.ResourceOwnershipRepository;
import com.contentapp.security.abac.PermissionContext;
import com.contentapp.security.abac.ResourceAttribute;
import com.contentapp.security.abac.UserAttribute;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PermissionEvaluator {

    private final PermissionRepository permissionRepository;
    private final ResourceOwnershipRepository resourceOwnershipRepository;

    public boolean hasPermission(String action, String resource) {
        PermissionContext context = PermissionContext.of(action, resource);
        return evaluatePermission(context);
    }

    public boolean hasPermission(String action, String resource, Long resourceId) {
        PermissionContext context = PermissionContext.of(action, resource);
        context.setResourceAttr(buildResourceAttribute(resource, resourceId));
        return evaluatePermission(context);
    }

    public boolean hasPermission(String action, String resource, Object resourceEntity) {
        PermissionContext context = PermissionContext.of(action, resource);
        context.setResourceAttr(buildResourceAttributeFromEntity(resourceEntity));
        return evaluatePermission(context);
    }

    public boolean evaluatePermission(PermissionContext context) {
        UserAttribute userAttr = getCurrentUserAttribute();
        if (userAttr == null) {
            log.warn("No authenticated user found");
            return false;
        }
        
        context.setUser(userAttr);
        return evaluateRbac(context) || evaluateAbac(context) || evaluateAcl(context);
    }

    private boolean evaluateRbac(PermissionContext context) {
        if (context.getUser().isAdmin() || context.getUser().isOwner()) {
            return true;
        }

        String permissionCode = buildPermissionCode(context.getAction(), context.getResource());
        
        List<Permission> rolePermissions = permissionRepository
                .findByRoles_IdIn(context.getUser().getRoles().stream()
                        .map(this::getRoleId)
                        .collect(Collectors.toList()));

        return rolePermissions.stream()
                .anyMatch(p -> p.getCode().equals(permissionCode) || 
                              p.getCode().equals(context.getAction() + "_" + context.getResource()));
    }

    private boolean evaluateAbac(PermissionContext context) {
        if (context.getResourceAttr() == null) {
            return false;
        }

        if (context.getUser().isAdmin() || context.getUser().isOwner()) {
            return true;
        }

        if (context.getAction().equals("READ") && context.getResourceAttr().isPublished()) {
            return true;
        }

        return evaluateConditionalAbac(context);
    }

    private boolean evaluateConditionalAbac(PermissionContext context) {
        return false;
    }

    private boolean evaluateAcl(PermissionContext context) {
        if (context.getResourceAttr() == null || context.getResourceAttr().getResourceId() == null) {
            return false;
        }

        if (context.getUser().isAdmin() || context.getUser().isOwner()) {
            return true;
        }

        return resourceOwnershipRepository.existsByResourceTypeAndResourceIdAndOwnerId(
                context.getResource(),
                context.getResourceAttr().getResourceId(),
                context.getUser().getUserId()
        );
    }

    private UserAttribute getCurrentUserAttribute() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal() == null) {
            return null;
        }

        if (auth.getPrincipal() instanceof CustomUserDetails) {
            CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
            User user = userDetails.getUser();

            Set<String> roles = user.getRoles().stream()
                    .map(r -> r.getName().name())
                    .collect(Collectors.toSet());

            Set<String> permissions = getPermissionsForRoles(user.getRoles());

            return UserAttribute.builder()
                    .userId(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .roles(roles)
                    .permissions(permissions)
                    .isOwner(roles.contains("OWNER"))
                    .isAdmin(roles.contains("ADMIN"))
                    .isEditor(roles.contains("EDITOR"))
                    .build();
        }

        return null;
    }

    private Set<String> getPermissionsForRoles(Set<Role> roles) {
        Set<String> permissions = new HashSet<>();
        for (Role role : roles) {
            List<Permission> rolePermissions = permissionRepository.findByRoles_Id(role.getId());
            rolePermissions.forEach(p -> permissions.add(p.getCode()));
        }
        return permissions;
    }

    private Long getRoleId(Role role) {
        return role.getId();
    }

    private String buildPermissionCode(String action, String resource) {
        return action + "_" + resource;
    }

    private ResourceAttribute buildResourceAttribute(String resourceType, Long resourceId) {
        Optional<ResourceOwnership> ownership = resourceOwnershipRepository
                .findByResourceTypeAndResourceId(resourceType, resourceId);

        return ownership.map(o -> ResourceAttribute.builder()
                .resourceType(resourceType)
                .resourceId(resourceId)
                .ownerId(o.getOwnerId())
                .ownerUsername(o.getOwnerUsername())
                .build()).orElse(null);
    }

    private ResourceAttribute buildResourceAttributeFromEntity(Object entity) {
        if (entity == null) {
            return null;
        }

        try {
            java.lang.reflect.Method getIdMethod = entity.getClass().getMethod("getId");
            Long id = (Long) getIdMethod.invoke(entity);

            ResourceAttribute.ResourceAttributeBuilder builder = ResourceAttribute.builder()
                    .resourceId(id)
                    .resourceType(entity.getClass().getSimpleName());

            try {
                java.lang.reflect.Method getOwnerIdMethod = entity.getClass().getMethod("getOwnerId");
                builder.ownerId((Long) getOwnerIdMethod.invoke(entity));
            } catch (NoSuchMethodException ignored) {}

            return builder.build();
        } catch (Exception e) {
            log.error("Error building resource attribute", e);
            return null;
        }
    }

    public void grantOwnership(String resourceType, Long resourceId, User owner) {
        ResourceOwnership ownership = ResourceOwnership.builder()
                .resourceType(resourceType)
                .resourceId(resourceId)
                .ownerId(owner.getId())
                .ownerUsername(owner.getUsername())
                .owner(owner)
                .build();
        resourceOwnershipRepository.save(ownership);
    }
}