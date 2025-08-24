package com.fracs.access_management_service.aspects;

import com.fracs.access_management_service.annotations.ServiceAuthorize;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

@Aspect
@Component
public class ServiceAuthorizationAspect {

    @Value("${fracs.app.service-jwt-token:default-service-token}")
    private String serviceJwtToken;

    @Around("@annotation(com.fracs.access_management_service.annotations.ServiceAuthorize)")
    public Object authorize(ProceedingJoinPoint joinPoint) throws Throwable {
        // Get request attributes
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Request context not available");
        }

        // Get HttpServletRequest
        HttpServletRequest request = attributes.getRequest();

        // Get authorization token from header
        String serviceApiKey = request.getHeader("Service-Api-Key");

        // Check if authorization is required for this method
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        ServiceAuthorize annotation = signature.getMethod().getAnnotation(ServiceAuthorize.class);

        if (annotation.required()) {
            // If service API key is missing or doesn't match the expected value, deny
            // access
            if (serviceApiKey == null || !serviceApiKey.equals(serviceJwtToken)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: Invalid service API key");
            }
        }

        // If we get here, service is authorized to proceed
        return joinPoint.proceed();
    }
}
