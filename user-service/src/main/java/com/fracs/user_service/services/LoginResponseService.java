package com.fracs.user_service.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fracs.user_service.commons.enums.ErrorCode;
import com.fracs.user_service.commons.enums.SuccessCode;
import com.fracs.user_service.repositories.IUserRepository;
import com.fracs.user_service.utils.JwtUtils;

import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.responses.AuthResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

/**
 * Service to handle common login response logic
 * Used by both API controllers and authentication handlers
 */
@Service
public class LoginResponseService {

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RefreshTokenService refreshTokenService;

    /**
     * Validates user account status and creates successful login response
     * 
     * @param userDetails the authenticated user details
     * @return SuccessResponse with auth tokens or ErrorResponse if validation fails
     */
    public Object createLoginResponse(UserDetailsImpl userDetails) {
        // Check if the user has verified their email and is active
        Optional<User> userOpt = userRepository.findByUsername(userDetails.getUsername());
        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // Check if the user is active
            if (Boolean.FALSE.equals(user.getIsActive())) {
                return new ErrorResponse(
                        ErrorCode.USER_INACTIVE.getHttpStatus().value(),
                        ErrorCode.USER_INACTIVE.getMessage(),
                        "Your account has been deactivated. Please contact support for assistance.");
            }

            // Check if email is verified
            if (Boolean.FALSE.equals(user.getEmailVerified())) {
                return new ErrorResponse(
                        ErrorCode.EMAIL_NOT_VERIFIED.getHttpStatus().value(),
                        ErrorCode.EMAIL_NOT_VERIFIED.getMessage(),
                        "Please check your email inbox for verification");
            }
        }

        // Generate JWT token
        String jwt = jwtUtils.generateJwtToken(userDetails);

        // Get user roles
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        // Create refresh token
        String refreshToken = refreshTokenService.createRefreshToken(userDetails.getId()).getToken();

        // Create successful authentication response
        AuthResponse authResponse = new AuthResponse(
                jwt,
                refreshToken,
                userDetails.getUsername(),
                userDetails.getEmail(),
                roles);

        return new SuccessResponse(
                SuccessCode.LOGIN_SUCCESS.getHttpStatus().value(),
                SuccessCode.LOGIN_SUCCESS.getMessage(),
                authResponse);
    }

    /**
     * Check if user account is valid for login
     * 
     * @param username the username to check
     * @return LoginValidationResult containing validation details
     */
    public LoginValidationResult validateUserAccount(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return new LoginValidationResult(false,
                    ErrorCode.UNAUTHORIZED.getHttpStatus().value(),
                    ErrorCode.UNAUTHORIZED.getMessage(),
                    "User not found");
        }

        User user = userOpt.get();

        // Check if the user is active
        if (Boolean.FALSE.equals(user.getIsActive())) {
            return new LoginValidationResult(false,
                    ErrorCode.USER_INACTIVE.getHttpStatus().value(),
                    ErrorCode.USER_INACTIVE.getMessage(),
                    "Your account has been deactivated. Please contact support for assistance.");
        }

        // Check if email is verified
        if (Boolean.FALSE.equals(user.getEmailVerified())) {
            return new LoginValidationResult(false,
                    ErrorCode.EMAIL_NOT_VERIFIED.getHttpStatus().value(),
                    ErrorCode.EMAIL_NOT_VERIFIED.getMessage(),
                    "Please check your email inbox for verification");
        }

        return new LoginValidationResult(true, 200, "OK", "Account is valid");
    }

    /**
     * Result class for login validation
     */
    public static class LoginValidationResult {
        private final boolean valid;
        private final int statusCode;
        private final String message;
        private final String details;

        public LoginValidationResult(boolean valid, int statusCode, String message, String details) {
            this.valid = valid;
            this.statusCode = statusCode;
            this.message = message;
            this.details = details;
        }

        public boolean isValid() {
            return valid;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public String getMessage() {
            return message;
        }

        public String getDetails() {
            return details;
        }
    }
}
