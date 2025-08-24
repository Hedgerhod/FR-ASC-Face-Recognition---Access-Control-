package com.fracs.access_management_service.configs;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class FeignClientInterceptor implements RequestInterceptor {

    @Value("${fracs.app.service-jwt-token:default-service-token}")
    private String serviceJwtToken;

    @Override
    public void apply(RequestTemplate template) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String userId = request.getHeader("X-User-Id");
            String roles = request.getHeader("X-Roles");
            if (userId != null) template.header("X-User-Id", userId);
            if (roles != null) template.header("X-Roles", roles);
        }
        // Luôn truyền Service-Api-Key
        template.header("Service-Api-Key", serviceJwtToken);
    }
}