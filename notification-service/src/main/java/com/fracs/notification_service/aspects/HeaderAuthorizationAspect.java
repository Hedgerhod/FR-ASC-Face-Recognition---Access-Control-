package com.fracs.notification_service.aspects;

import java.util.Arrays;
import java.util.List;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import com.fracs.notification_service.annotations.HeaderAuthorize;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@Slf4j
public class HeaderAuthorizationAspect {

    @Around("@annotation(com.fracs.notification_service.annotations.HeaderAuthorize)")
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

        // Debug logging
        log.debug("=== HEADER AUTHORIZATION DEBUG ===");
        log.debug("X-Roles header: {}", rolesHeader);
        log.debug("Request URI: {}", request.getRequestURI());

        // If roles header is missing, deny access
        if (rolesHeader == null || rolesHeader.isEmpty()) {
            log.warn("No X-Roles header found for request to: {}", request.getRequestURI());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: No roles provided");
        }

        // Parse roles from header (comma-separated)
        List<String> userRoles = Arrays.asList(rolesHeader.split(","));
        log.debug("User roles from header: {}", userRoles);

        // Get required roles from annotation
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        HeaderAuthorize annotation = signature.getMethod().getAnnotation(HeaderAuthorize.class);

        log.debug("Required roles: {}", Arrays.toString(annotation.value()));

        // Check if user has any of the required roles
        if (annotation.value().length > 0) {
            boolean hasPermission = false;

            for (String requiredRole : annotation.value()) {
                log.debug("Checking required role: {} against user roles: {}", requiredRole, userRoles);
                if (userRoles.contains(requiredRole.trim())) {
                    hasPermission = true;
                    log.debug("Permission granted - Found matching role: {}", requiredRole);
                    break;
                }
            }

            if (!hasPermission) {
                log.warn("Permission denied - No matching roles found. Required: {}, User has: {}",
                        Arrays.toString(annotation.value()), userRoles);
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Access denied: Insufficient permissions. Required roles: "
                                + Arrays.toString(annotation.value()));
            }
        }

        log.debug("=== END AUTHORIZATION DEBUG ===");

        // If we get here, permission is granted
        return joinPoint.proceed();
    }
}