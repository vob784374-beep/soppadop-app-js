package com.contentapp.config;

import com.contentapp.entity.Permission;
import com.contentapp.entity.Role;
import com.contentapp.repository.PermissionRepository;
import com.contentapp.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class PermissionDataInitializer implements CommandLineRunner {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {
        if (permissionRepository.count() == 0) {
            initializePermissions();
        }
    }

    private void initializePermissions() {
        Role.RoleName adminRole = Role.RoleName.ADMIN;
        Role.RoleName editorRole = Role.RoleName.EDITOR;
        Role.RoleName userRole = Role.RoleName.USER;

        Role admin = roleRepository.findByName(adminRole).orElse(null);
        Role editor = roleRepository.findByName(editorRole).orElse(null);
        Role user = roleRepository.findByName(userRole).orElse(null);

        List<Permission> permissions = Arrays.asList(
            createPermission("READ_ARTICLE", "Read Article", "Article", "READ", admin, editor, user),
            createPermission("CREATE_ARTICLE", "Create Article", "Article", "CREATE", admin, editor),
            createPermission("UPDATE_ARTICLE", "Update Article", "Article", "UPDATE", admin, editor),
            createPermission("DELETE_ARTICLE", "Delete Article", "Article", "DELETE", admin),
            createPermission("PUBLISH_ARTICLE", "Publish Article", "Article", "PUBLISH", admin, editor),

            createPermission("READ_CATEGORY", "Read Category", "Category", "READ", admin, editor, user),
            createPermission("CREATE_CATEGORY", "Create Category", "Category", "CREATE", admin),
            createPermission("UPDATE_CATEGORY", "Update Category", "Category", "UPDATE", admin),
            createPermission("DELETE_CATEGORY", "Delete Category", "Category", "DELETE", admin),

            createPermission("READ_TAG", "Read Tag", "Tag", "READ", admin, editor, user),
            createPermission("CREATE_TAG", "Create Tag", "Tag", "CREATE", admin, editor),
            createPermission("UPDATE_TAG", "Update Tag", "Tag", "UPDATE", admin, editor),
            createPermission("DELETE_TAG", "Delete Tag", "Tag", "DELETE", admin),

            createPermission("MANAGE_USERS", "Manage Users", "User", "MANAGE", admin),
            createPermission("VIEW_DASHBOARD", "View Dashboard", "Dashboard", "READ", admin, editor),

            createPermission("MANAGE_SETTINGS", "Manage Settings", "Settings", "MANAGE", admin)
        );

        permissionRepository.saveAll(permissions);
        log.info("Initialized {} permissions", permissions.size());
    }

    private Permission createPermission(String code, String name, String resource, String action, Role... roles) {
        return Permission.builder()
                .code(code)
                .name(name)
                .description("Permission to " + action.toLowerCase() + " " + resource.toLowerCase())
                .resource(resource)
                .action(action)
                .roles(new HashSet<>(Arrays.asList(roles)))
                .build();
    }
}