package com.fracs.package_service.configs.filters;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filter for API Gateway authentication.
 * 
 * This filter extracts user information from trusted headers set by the API
 * Gateway:
 * - X-User-Id: The authenticated user's ID
 * - X-Roles: Comma-separated list of user roles
 * 
 * It populates the SecurityContext with this information, enabling role-based
 * authorization without JWT token validation. This filter is only active
 * when the 'gateway' profile is enabled.
 */
@Component
public class GatewayHeaderAuthFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(GatewayHeaderAuthFilter.class);

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        try {
            String userId = request.getHeader("X-User-Id");
            String rolesHeader = request.getHeader("X-Roles");

            if (userId != null && !userId.isEmpty() && rolesHeader != null && !rolesHeader.isEmpty()) {
                // Parse comma-separated roles and convert to authorities
                List<GrantedAuthority> authorities = Arrays.stream(rolesHeader.split(","))
                        .map(role -> new SimpleGrantedAuthority(role.trim()))
                        .map(authority -> (GrantedAuthority) authority)
                        .toList();

                // Create and set authentication token in SecurityContext
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userId,
                        null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else {
                logger.debug("No valid authentication headers found");
            }
        } catch (Exception e) {
            logger.error("Failed to process gateway authentication headers: {}", e.getMessage());
            SecurityContextHolder.clearContext(); // Clear context on error for security
        }

        filterChain.doFilter(request, response);
    }
}
