package com.fracs.user_service.security.jwt;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fracs.user_service.commons.enums.ErrorCode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import vn.edu.fpt.model.responses.ErrorResponse;

@Component
public class AuthEntryPointJwt implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(AuthEntryPointJwt.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException authException) throws IOException {
        logger.error("Unauthorized error: {}", authException.getMessage());

        // Check if it's a login attempt
        if (request.getRequestURI().equals("/api/auth/login")) {
            // This is likely a failed login attempt
            ErrorResponse errorResponse;

            if (authException instanceof BadCredentialsException) {
                errorResponse = new ErrorResponse(
                        ErrorCode.UNAUTHORIZED.getHttpStatus().value(),
                        ErrorCode.UNAUTHORIZED.getMessage(),
                        "The username or password you entered is incorrect");
            } else {
                errorResponse = new ErrorResponse(
                        ErrorCode.UNAUTHORIZED.getHttpStatus().value(),
                        ErrorCode.UNAUTHORIZED.getMessage(),
                        "Authentication failed: " + authException.getMessage());
            }

            response.setStatus(ErrorCode.UNAUTHORIZED.getHttpStatus().value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
        } else {
            // Regular unauthorized access attempt
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Error: Unauthorized");
        }
    }
}
