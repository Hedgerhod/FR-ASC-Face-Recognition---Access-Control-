package com.fracs.user_service.controllers;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fracs.user_service.services.IAuthenticationService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import vn.edu.fpt.model.requests.ForgotPasswordRequest;
import vn.edu.fpt.model.requests.LoginRequest;
import vn.edu.fpt.model.requests.RegisterCustomerRequest;
import vn.edu.fpt.model.requests.TokenRefreshRequest;
import vn.edu.fpt.model.responses.AuthResponse;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {
    @Autowired
    private IAuthenticationService authenticationService;

    @PostMapping("/login")
    public BaseResponse authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        return authenticationService.login(loginRequest);
    }

    @PostMapping("/register")
    public BaseResponse registerUser(@Valid @RequestBody RegisterCustomerRequest registerRequest) {
        return authenticationService.register(registerRequest);
    }

    // Pure OAuth2 Flow endpoints (MAIN ENDPOINTS)
    @GetMapping("/login/google/url")
    public BaseResponse getGoogleLoginUrl(@RequestParam(required = false) String redirectUri) {
        return authenticationService.getGoogleOAuthUrl(redirectUri, "login");
    }

    @GetMapping("/register/google/url")
    public BaseResponse getGoogleRegisterUrl(@RequestParam(required = false) String redirectUri) {
        return authenticationService.getGoogleOAuthUrl(redirectUri, "register");
    }

    // Unified Google callback endpoint - matches Google Cloud Console setup
    @GetMapping("/google/callback")
    public void handleGoogleCallback(
            @RequestParam String code,
            @RequestParam String state,
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String flow,
            HttpServletResponse response) throws IOException {

        // Determine flow from state or fallback to login
        String actualFlow = (flow != null && !flow.isEmpty())
                ? flow
                : (state != null && state.startsWith("register_")) ? "register" : "login";

        // Call service to handle the callback
        BaseResponse result = authenticationService.handleGoogleOAuthCallback(code, state, error, actualFlow);

        // If it's Google registration and user info is retrieved → return JSON for FE
        // to open registration form
        if ("register".equals(actualFlow)
                && result.getStatusCode() == 200
                && result.getMessage().equals("User information retrieved from Google")) {
            response.setContentType("application/json");
            response.getWriter().write(new ObjectMapper().writeValueAsString(result));
            return;
        }

        // If login is successful → redirect to FE
        if (result instanceof SuccessResponse success
                && success.getMessage().equals("Login successful")
                && success.getData() instanceof AuthResponse auth) {

            String redirectUrl = UriComponentsBuilder
                    .fromUriString("https://fracs.tech/oauth/callback")
                    .queryParam("token", auth.getToken())
                    .queryParam("refreshToken", auth.getRefreshToken())
                    .queryParam("email", auth.getEmail())
                    .queryParam("username", auth.getUsername())
                    .queryParam("roles", String.join(",", auth.getRoles()))
                    .queryParam("type", auth.getType())
                    .build()
                    .toUriString();

            response.sendRedirect(redirectUrl);
            return;
        }

        // Otherwise: redirect to /login with error
        String errorRedirect = UriComponentsBuilder
                .fromUriString("http://fracs.tech/oauth/callback")
                .queryParam("error", result.getMessage())
                .build()
                .toUriString();

        response.sendRedirect(errorRedirect);
    }

    @GetMapping("/verify")
    public BaseResponse verifyEmail(@RequestParam String token) {
        return authenticationService.verifyEmail(token);
    }

    @PostMapping("/refreshtoken")
    public BaseResponse refreshtoken(@Valid @RequestBody TokenRefreshRequest request) {
        return authenticationService.refreshToken(request);
    }

    @PostMapping("/logout")
    public BaseResponse logoutUser(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        // This endpoint requires authentication, which means the token
        // will be automatically validated before reaching this point
        return authenticationService.logout(authHeader);
    }

    @PostMapping("/forgot-password")
    public BaseResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest forgotPasswordRequest) {
        return authenticationService.forgotPassword(forgotPasswordRequest);
    }
}
