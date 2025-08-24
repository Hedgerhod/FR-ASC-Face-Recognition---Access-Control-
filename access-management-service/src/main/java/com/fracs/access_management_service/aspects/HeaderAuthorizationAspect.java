package com.fracs.access_management_service.aspects;

import com.fracs.access_management_service.annotations.HeaderAuthorize;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@Aspect
@Component
public class HeaderAuthorizationAspect {

    @Around("@annotation(com.fracs.access_management_service.annotations.HeaderAuthorize)")
    public Object authorize(ProceedingJoinPoint joinPoint) throws Throwable {
        // Get request attributes
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Request context not available");
        }

        // Get HttpServletRequest
        HttpServletRequest request = attributes.getRequest();

        // Get roles from header
        String rolesHeader = request.getHeader("X-Roles");

        // If roles header is missing, deny access
        if (rolesHeader == null || rolesHeader.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: No roles provided");
        }

        // Parse roles from header (comma-separated)
        List<String> userRoles = Arrays.asList(rolesHeader.split(","));

        // Get required roles from annotation
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        HeaderAuthorize annotation = signature.getMethod().getAnnotation(HeaderAuthorize.class);

        // Check if user has any of the required roles
        if (annotation.value().length > 0) {
            boolean hasPermission = false;

            for (String requiredRole : annotation.value()) {
                if (userRoles.contains(requiredRole)) {
                    hasPermission = true;
                    break;
                }
            }

            if (!hasPermission) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: Insufficient permissions");
            }
        }

        // If we get here, permission is granted
        return joinPoint.proceed();
    }
}
