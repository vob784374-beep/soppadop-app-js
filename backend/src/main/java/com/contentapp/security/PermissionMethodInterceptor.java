package com.contentapp.security;

import com.contentapp.annotation.Permission;
import com.contentapp.security.abac.PermissionContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class PermissionMethodInterceptor {

    private final PermissionEvaluator permissionEvaluator;

    @Around("@annotation(com.contentapp.annotation.Permission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Permission permission = signature.getMethod().getAnnotation(Permission.class);

        String action = permission.action();
        String resource = permission.resource();

        if (resource.isEmpty()) {
            resource = signature.getDeclaringType().getSimpleName().replace("Controller", "");
        }

        PermissionContext context = PermissionContext.of(action, resource);

        if (!permission.resourceIdParam().isEmpty()) {
            Object[] args = joinPoint.getArgs();
            String[] paramNames = signature.getParameterNames();
            for (int i = 0; i < paramNames.length; i++) {
                if (paramNames[i].equals(permission.resourceIdParam()) && args[i] instanceof Long) {
                    context.setResourceAttr(
                        com.contentapp.security.abac.ResourceAttribute.builder()
                            .resourceId((Long) args[i])
                            .resourceType(resource)
                            .build()
                    );
                    break;
                }
            }
        }

        boolean hasPermission = permissionEvaluator.evaluatePermission(context);
        if (!hasPermission) {
            throw new org.springframework.security.access.AccessDeniedException(
                "Access denied: insufficient permissions for " + action + " on " + resource
            );
        }

        return joinPoint.proceed();
    }
}