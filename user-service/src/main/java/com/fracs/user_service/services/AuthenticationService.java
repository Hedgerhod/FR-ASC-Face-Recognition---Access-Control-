package com.fracs.user_service.services;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.fracs.user_service.clients.AccessManagementServiceClient;
import com.fracs.user_service.commons.enums.ErrorCode;
import com.fracs.user_service.commons.enums.SuccessCode;
import com.fracs.user_service.repositories.ICustomerRepository;
import com.fracs.user_service.repositories.IRoleRepository;
import com.fracs.user_service.repositories.IUserRepository;
import com.fracs.user_service.repositories.IUserRoleRepository;
import com.fracs.user_service.utils.HttpRequestUtils;
import com.fracs.user_service.utils.JwtUtils;
import com.fracs.user_service.utils.PasswordGeneratorUtil;
import com.fracs.user_service.utils.StringUtils;

import vn.edu.fpt.common.audit.AuditLog;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.RefreshToken;
import vn.edu.fpt.model.entities.Role;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.entities.UserRole;
import vn.edu.fpt.model.enums.AuditActionType;
import vn.edu.fpt.model.requests.ForgotPasswordRequest;
import vn.edu.fpt.model.requests.GoogleCallbackRequest;
import vn.edu.fpt.model.requests.GoogleLoginRequest;
import vn.edu.fpt.model.requests.GoogleRegisterRequest;
import vn.edu.fpt.model.requests.LoginRequest;
import vn.edu.fpt.model.requests.RegisterCustomerRequest;
import vn.edu.fpt.model.requests.TokenRefreshRequest;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.AuthResponse;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;
import vn.edu.fpt.model.responses.TokenRefreshResponse;

@Service
public class AuthenticationService implements IAuthenticationService {

        private static final Logger log = LoggerFactory.getLogger(AuthenticationService.class);

        @Autowired
        private AuthenticationManager authenticationManager;

        @Autowired
        private IUserRepository userRepository;

        @Autowired
        private ICustomerRepository customerRepository;

        @Autowired
        private IRoleRepository roleRepository;

        @Autowired
        private IUserRoleRepository userRoleRepository;

        @Autowired
        private GatewayTokenClient gatewayTokenClient;

        @Autowired
        private PasswordEncoder encoder;

        @Autowired
        private JwtUtils jwtUtils;

        @Autowired
        private RefreshTokenService refreshTokenService;

        @Autowired
        private TokenBlacklistService tokenBlacklistService;

        @Autowired
        private VerificationService verificationService;

        @Autowired
        private NotificationService notificationService;

        @Autowired
        private EmailValidationService emailValidationService;

        @Autowired
        private GoogleOAuthService googleOAuthService;

        @Autowired
        private AccessManagementServiceClient accessManagementServiceClient;

        @Autowired
        private IUserService userService;

        @Autowired
        private ISecurityGuardLoginLogService securityGuardLoginLogService;

        @Autowired
        private IAuditLogService auditLogService;

        @Override
        public BaseResponse login(LoginRequest loginRequest) {
                try {
                        log.info("Login attempt for username: {}", loginRequest.getUsername());

                        // Check if user exists and get user details before authentication
                        Optional<User> userOpt = userRepository.findByUsername(loginRequest.getUsername());
                        if (userOpt.isPresent()) {
                                User user = userOpt.get();

                                // Check if the user is active before attempting authentication
                                if (Boolean.FALSE.equals(user.getIsActive())) {
                                        return new ErrorResponse(
                                                        ErrorCode.USER_INACTIVE.getHttpStatus().value(),
                                                        ErrorCode.USER_INACTIVE.getMessage(),
                                                        "Your account has been deactivated. Please contact support for assistance.");
                                }

                                // Check if email is verified before attempting authentication
                                if (Boolean.FALSE.equals(user.getEmailVerified())) {
                                        return new ErrorResponse(
                                                        ErrorCode.EMAIL_NOT_VERIFIED.getHttpStatus().value(),
                                                        ErrorCode.EMAIL_NOT_VERIFIED.getMessage(),
                                                        "Please check your email inbox for verification");
                                }
                        } else {
                                log.warn("Login failed: User not found for username: {}", loginRequest.getUsername());
                                return new ErrorResponse(
                                                ErrorCode.USER_NOT_FOUND.getHttpStatus().value(),
                                                ErrorCode.USER_NOT_FOUND.getMessage(),
                                                "User account not found. Please verify your username.");
                        }

                        // Now perform authentication
                        Authentication authentication = authenticationManager.authenticate(
                                        new UsernamePasswordAuthenticationToken(loginRequest.getUsername(),
                                                        loginRequest.getPassword()));

                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

                        List<String> roles = userDetails.getAuthorities().stream()
                                        .map(item -> item.getAuthority())
                                        .collect(Collectors.toList());

                        // Check if user has SECURITY_GUARD role, they must have a duty schedule at
                        // current time
                        if (roles.contains("ROLE_SECURITY_GUARD") || roles.contains("SECURITY_GUARD")) {
                                try {
                                        Object guardData = userService.getGuardByUserId(userDetails.getId());

                                        if (guardData instanceof java.util.Map<?, ?> guardMap) {
                                                Object personIdObj = guardMap.get("personId");
                                                if (personIdObj instanceof Integer personId) {
                                                        ApiResponse<?> scheduleResponse = accessManagementServiceClient
                                                                        .getCurrentControlPointForGuard(personId);

                                                        // If response is successful and data is null, it means no duty
                                                        // schedule
                                                        if (scheduleResponse.isSuccess()
                                                                        && scheduleResponse.getData() == null) {
                                                                log.warn("Security guard login denied: No active schedule found for person ID: {} (user ID: {})",
                                                                                personId, userDetails.getId());

                                                                // Log failed login due to no schedule
                                                                try {
                                                                        securityGuardLoginLogService.logFailedLogin(
                                                                                        personId,
                                                                                        userDetails.getId(),
                                                                                        "No active schedule found",
                                                                                        HttpRequestUtils.getClientIpAddress(),
                                                                                        HttpRequestUtils.getUserAgent());
                                                                } catch (Exception logException) {
                                                                        log.error("Error logging failed security guard login: {}",
                                                                                        logException.getMessage());
                                                                }

                                                                return new ErrorResponse(
                                                                                ErrorCode.FORBIDDEN.getHttpStatus()
                                                                                                .value(),
                                                                                "Access denied: You are not scheduled for duty at this time",
                                                                                "Security guards can only login during their scheduled shifts. Please check your work schedule.");
                                                        }
                                                }
                                        }
                                } catch (Exception e) {
                                        log.error("Error checking guard schedule for user: {} - {}",
                                                        userDetails.getUsername(), e.getMessage());
                                        // Allow login if there's an error calling service to avoid unnecessary blocking
                                }
                        }

                        String jwt = jwtUtils.generateJwtToken(userDetails);

                        String refreshToken = refreshTokenService.createRefreshToken(userDetails.getId()).getToken();

                        AuthResponse authResponse = new AuthResponse(
                                        jwt,
                                        refreshToken,
                                        userDetails.getUsername(),
                                        userDetails.getEmail(),
                                        roles);

                        // Log successful user login with user details and response
                        logUserLogin(userDetails.getId(), userDetails.getUsername(), roles, authResponse);
                        log.info("Login successful for user: {} with roles: {}", userDetails.getUsername(),
                                        String.join(", ", roles));

                        // Note: Security guard login logging will be handled by frontend after fetching
                        // control points to ensure accurate control point assignment

                        return new SuccessResponse(
                                        SuccessCode.LOGIN_SUCCESS.getHttpStatus().value(),
                                        SuccessCode.LOGIN_SUCCESS.getMessage(),
                                        authResponse);
                } catch (BadCredentialsException e) {
                        log.warn("Login failed: Invalid credentials for user: {}", loginRequest.getUsername());

                        // Log failed login for security guards (if we can identify them)
                        try {
                                Optional<User> userOpt = userRepository.findByUsername(loginRequest.getUsername());
                                if (userOpt.isPresent()) {
                                        User user = userOpt.get();
                                        // Check if user is a security guard
                                        boolean isSecurityGuard = user.getUserRoles().stream()
                                                        .anyMatch(userRole -> userRole.getRoleID().getRoleName()
                                                                        .equals("SECURITY_GUARD")
                                                                        || userRole.getRoleID().getRoleName()
                                                                                        .equals("ROLE_SECURITY_GUARD"));

                                        if (isSecurityGuard && user.getPersonId() != null) {
                                                securityGuardLoginLogService.logFailedLogin(
                                                                user.getPersonId().getId(),
                                                                user.getId(),
                                                                "Invalid credentials",
                                                                HttpRequestUtils.getClientIpAddress(),
                                                                HttpRequestUtils.getUserAgent());
                                        }
                                }
                        } catch (Exception logException) {
                                log.error("Error logging failed security guard login: {}", logException.getMessage());
                        }

                        return new ErrorResponse(
                                        ErrorCode.UNAUTHORIZED.getHttpStatus().value(),
                                        "Invalid username or password. Please check your credentials and try again.",
                                        "Invalid username or password. Please check your credentials and try again.");
                } catch (DisabledException e) {
                        log.warn("Login failed: Account disabled for user: {}", loginRequest.getUsername());
                        return new ErrorResponse(
                                        ErrorCode.USER_INACTIVE.getHttpStatus().value(),
                                        ErrorCode.USER_INACTIVE.getMessage(),
                                        "Your account has been deactivated. Please contact support for assistance.");
                } catch (LockedException e) {
                        log.warn("Login failed: Account locked for user: {}", loginRequest.getUsername());
                        return new ErrorResponse(
                                        ErrorCode.FORBIDDEN.getHttpStatus().value(),
                                        "Your account has been locked due to security reasons. Please contact support.",
                                        "Your account has been locked due to security reasons. Please contact support.");
                } catch (UsernameNotFoundException e) {
                        log.warn("Login failed: User not found: {}", loginRequest.getUsername());
                        return new ErrorResponse(
                                        ErrorCode.USER_NOT_FOUND.getHttpStatus().value(),
                                        ErrorCode.USER_NOT_FOUND.getMessage(),
                                        "User account not found. Please verify your username.");
                } catch (AuthenticationException e) {
                        log.warn("Login failed for user: {} - {}", loginRequest.getUsername(), e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.UNAUTHORIZED.getHttpStatus().value(),
                                        "Authentication failed. Please try again or contact support if the problem persists.",
                                        "Authentication failed. Please try again or contact support if the problem persists.");
                } catch (Exception e) {
                        log.error("Unexpected error during login for user: {}", loginRequest.getUsername(), e);
                        return new ErrorResponse(
                                        ErrorCode.INTERNAL_ERROR.getHttpStatus().value(),
                                        "An unexpected error occurred. Please try again later.",
                                        "An unexpected error occurred. Please try again later.");
                }
        }

        @Override
        public BaseResponse register(RegisterCustomerRequest registerRequest) {
                log.info("Registration attempt for username: {}, email: {}", registerRequest.getUsername(),
                                registerRequest.getEmail());

                // Check if username already exists
                if (userRepository.existsByUsername(registerRequest.getUsername())) {
                        return new ErrorResponse(
                                        ErrorCode.USERNAME_ALREADY_EXISTS.getHttpStatus().value(),
                                        ErrorCode.USERNAME_ALREADY_EXISTS.getMessage(),
                                        "Please choose a different username");
                }

                // Validate email format and check if it's a real email
                EmailValidationService.EmailValidationResult emailValidation = emailValidationService
                                .validateEmail(registerRequest.getEmail());

                if (!emailValidation.isValid()) {
                        return new ErrorResponse(
                                        ErrorCode.INVALID_EMAIL.getHttpStatus().value(),
                                        ErrorCode.INVALID_EMAIL.getMessage(),
                                        emailValidation.getMessage());
                }

                // Check if email already exists
                if (userRepository.existsByEmail(registerRequest.getEmail())) {
                        return new ErrorResponse(
                                        ErrorCode.EMAIL_ALREADY_EXISTS.getHttpStatus().value(),
                                        ErrorCode.EMAIL_ALREADY_EXISTS.getMessage(),
                                        "Please use a different email address");
                }

                // Validate phone number format
                if (registerRequest.getPhone() != null && !registerRequest.getPhone().isEmpty() &&
                                !StringUtils.isValidPhone(registerRequest.getPhone())) {
                        return new ErrorResponse(
                                        ErrorCode.INVALID_PHONE.getHttpStatus().value(),
                                        ErrorCode.INVALID_PHONE.getMessage(),
                                        "Please provide a valid phone number");
                }

                // Validate password strength
                if (!StringUtils.isValidPassword(registerRequest.getPassword())) {
                        return new ErrorResponse(
                                        ErrorCode.INVALID_PASSWORD.getHttpStatus().value(),
                                        ErrorCode.INVALID_PASSWORD.getMessage(),
                                        "Please use a stronger password");
                }

                // Assign default role (CUSTOMER) to newly registered account
                Optional<Role> optionalRole = roleRepository.findByRoleName("CUSTOMER");
                Role userRole;

                if (optionalRole.isPresent()) {
                        userRole = optionalRole.get();
                } else {
                        // Create new Customer role if not exists
                        userRole = Role.builder()
                                        .roleName("CUSTOMER")
                                        .description("Customer role with limited access")
                                        .build();
                        roleRepository.save(userRole);
                }

                // Create new customer with necessary information
                Customer customer = Customer.builder()
                                .companyName(registerRequest.getCompanyName())
                                .address(registerRequest.getAddress())
                                .phone(registerRequest.getPhone())
                                .email(registerRequest.getEmail())
                                .representativeName(registerRequest.getRepresentativeName())
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .isActive(true)
                                .build();

                // Save customer to database to auto-generate ID
                customer = customerRepository.save(customer);

                // Create new user account
                User user = User.builder()
                                .id(UUID.randomUUID())
                                .username(registerRequest.getUsername())
                                .passwordHash(encoder.encode(registerRequest.getPassword()))
                                .email(registerRequest.getEmail())
                                .fullName(registerRequest.getFullName())
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .isActive(true)
                                .customerID(customer)
                                .emailVerified(false) // Set email as not verified
                                .build();

                userRepository.save(user);

                UserRole ur = UserRole.builder()
                                .userID(user)
                                .roleID(userRole)
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();
                userRoleRepository.save(ur);

                log.info("Customer registration successful for username: {}, email: {}", registerRequest.getUsername(),
                                registerRequest.getEmail());

                try {
                        // Send verification email
                        verificationService.sendVerificationEmail(user);
                        return new SuccessResponse(
                                        SuccessCode.REGISTER_SUCCESS_With_VERIFY_EMAIL.getHttpStatus().value(),
                                        SuccessCode.REGISTER_SUCCESS_With_VERIFY_EMAIL.getMessage());
                } catch (Exception e) {
                        log.error("Failed to send verification email for user: {}", registerRequest.getEmail());
                        return new SuccessResponse(
                                        SuccessCode.REGISTER_SUCCESS_EMAIL_FAILED.getHttpStatus().value(),
                                        SuccessCode.REGISTER_SUCCESS_EMAIL_FAILED.getMessage());
                }
        }

        public BaseResponse registerWithGoogle(RegisterCustomerRequest registerRequest) {
                log.info("Google registration attempt for email: {}", registerRequest.getEmail());

                // Check if email already exists
                if (userRepository.existsByEmail(registerRequest.getEmail())) {
                        return new ErrorResponse(
                                        ErrorCode.EMAIL_ALREADY_EXISTS.getHttpStatus().value(),
                                        ErrorCode.EMAIL_ALREADY_EXISTS.getMessage(),
                                        "Please use a different email address");
                }

                // Assign default role (CUSTOMER) to newly registered account
                Optional<Role> optionalRole = roleRepository.findByRoleName("CUSTOMER");
                Role userRole;

                if (optionalRole.isPresent()) {
                        userRole = optionalRole.get();
                } else {
                        // Create new Customer role if not exists
                        userRole = Role.builder()
                                        .roleName("CUSTOMER")
                                        .description("Customer role with limited access")
                                        .build();
                        roleRepository.save(userRole);
                }

                // Create new customer with necessary information
                Customer customer = Customer.builder()
                                .companyName("") // Set empty string instead of null
                                .address("") // Set empty string instead of null
                                .phone("") // Set empty string instead of null
                                .email(registerRequest.getEmail())
                                .representativeName(registerRequest.getFullName())
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .isActive(true)
                                .build();

                // Save customer to database to auto-generate ID
                customer = customerRepository.save(customer);

                // Create new user account
                User user = User.builder()
                                .id(UUID.randomUUID())
                                .username(registerRequest.getUsername())
                                .email(registerRequest.getEmail())
                                .fullName(registerRequest.getFullName())
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .isActive(true)
                                .customerID(customer)
                                .emailVerified(true)
                                .build();

                userRepository.save(user);

                UserRole ur = UserRole.builder()
                                .userID(user)
                                .roleID(userRole)
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();
                userRoleRepository.save(ur);

                log.info("Google registration successful for email: {}", registerRequest.getEmail());
                return new SuccessResponse(
                                SuccessCode.REGISTER_SUCCESS.getHttpStatus().value(),
                                SuccessCode.REGISTER_SUCCESS.getMessage());
        }

        @Override
        public BaseResponse refreshToken(TokenRefreshRequest request) {
                String requestRefreshToken = request.getRefreshToken();

                return refreshTokenService.findByToken(requestRefreshToken)
                                .map(refreshTokenService::verifyExpiration)
                                .map(refreshToken -> {
                                        User user = refreshToken.getUser();

                                        // Generate new access token
                                        String token = jwtUtils.generateTokenFromUsername(user.getUsername());

                                        // Create new refresh token for the same device
                                        RefreshToken newRefreshToken = refreshTokenService
                                                        .createRefreshToken(user.getId());

                                        // Return both the new access token and the new refresh token
                                        TokenRefreshResponse refreshResponse = new TokenRefreshResponse(token,
                                                        newRefreshToken.getToken());

                                        return new SuccessResponse(
                                                        SuccessCode.TOKEN_REFRESHED.getHttpStatus().value(),
                                                        SuccessCode.TOKEN_REFRESHED.getMessage(),
                                                        refreshResponse);
                                })
                                .orElseThrow(() -> new RuntimeException(
                                                ErrorCode.REFRESH_TOKEN_NOT_FOUND.getMessage()));
        }

        @Override
        @AuditLog(action = AuditActionType.USER_LOGOUT, description = "User logout", resourceType = "User")
        public BaseResponse logout() {
                // Get the authenticated principal from the security context
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

                if (authentication != null && authentication.isAuthenticated() &&
                                !authentication.getPrincipal().toString().equals("anonymousUser")) {
                        // Get current user details from the authentication context
                        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
                        UUID userId = userDetails.getId();

                        log.info("User logout initiated for: {}", userDetails.getUsername());

                        // Get the JWT token from the request
                        String token = jwtUtils.getTokenFromContext();
                        if (token != null) {
                                // Add the token to the local blacklist
                                tokenBlacklistService.blacklistToken(token);

                                try {
                                        // Also notify API Gateway to blacklist the token
                                        String authHeader = "Bearer " + token;
                                        gatewayTokenClient.blacklistToken(authHeader);
                                } catch (Exception e) {
                                        log.error("Failed to blacklist token in API Gateway: {}", e.getMessage());
                                        // Continue with logout even if API Gateway call fails
                                }
                        }

                        // Delete the refresh token for this user
                        refreshTokenService.deleteByUserId(userId);

                        // Log logout for security guards
                        try {
                                Optional<User> userOpt = userRepository.findById(userId);
                                if (userOpt.isPresent()) {
                                        User user = userOpt.get();
                                        // Check if user is a security guard
                                        boolean isSecurityGuard = user.getUserRoles().stream()
                                                        .anyMatch(userRole -> userRole.getRoleID().getRoleName()
                                                                        .equals("SECURITY_GUARD")
                                                                        || userRole.getRoleID().getRoleName()
                                                                                        .equals("ROLE_SECURITY_GUARD"));

                                        if (isSecurityGuard && user.getPersonId() != null) {
                                                // Get current control point for the guard
                                                Integer controlPointId = null;
                                                try {
                                                        ApiResponse<?> scheduleResponse = accessManagementServiceClient
                                                                        .getCurrentControlPointForGuard(
                                                                                        user.getPersonId().getId());
                                                        if (scheduleResponse.isSuccess()
                                                                        && scheduleResponse.getData() != null) {
                                                                // Extract control point ID from response
                                                                if (scheduleResponse
                                                                                .getData() instanceof java.util.Map<?, ?> scheduleMap) {
                                                                        Object controlPointIdObj = scheduleMap
                                                                                        .get("controlPointId");
                                                                        if (controlPointIdObj instanceof Integer) {
                                                                                controlPointId = (Integer) controlPointIdObj;
                                                                        }
                                                                }
                                                        }
                                                } catch (Exception e) {
                                                        log.warn("Could not get control point for guard {} during logout: {}",
                                                                        user.getPersonId().getId(), e.getMessage());
                                                }

                                                securityGuardLoginLogService.logGuardLogout(
                                                                user.getPersonId().getId(),
                                                                userId,
                                                                controlPointId,
                                                                HttpRequestUtils.getClientIpAddress(),
                                                                HttpRequestUtils.getUserAgent());
                                        }
                                }
                        } catch (Exception e) {
                                log.error("Error logging security guard logout: {}", e.getMessage());
                                // Don't fail the logout if logging fails
                        }

                        // Clear the security context
                        SecurityContextHolder.clearContext();

                        log.info("User logout completed successfully for: {}", userDetails.getUsername());
                        return new SuccessResponse(
                                        SuccessCode.LOGOUT_SUCCESS.getHttpStatus().value(),
                                        SuccessCode.LOGOUT_SUCCESS.getMessage());
                }
                // If no authentication found, return unauthorized
                return new ErrorResponse(
                                ErrorCode.AUTHENTICATION_NOT_FOUND.getHttpStatus().value(),
                                ErrorCode.AUTHENTICATION_NOT_FOUND.getMessage(),
                                "No active session found");
        }

        @Override
        @AuditLog(action = AuditActionType.USER_LOGOUT, description = "User logout with auth header", resourceType = "User")
        public BaseResponse logout(String authHeader) {
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                        String token = authHeader.substring(7);

                        try {
                                // Validate the token to make sure it's not already expired or invalid
                                if (jwtUtils.validateJwtToken(token)) {
                                        // Extract user ID from token for refresh token deletion
                                        Map<String, Object> claims = jwtUtils.getAllClaimsFromToken(token);
                                        UUID userId = UUID.fromString(claims.get("sub").toString());

                                        // Add the token to the local blacklist
                                        tokenBlacklistService.blacklistToken(token);

                                        try {
                                                // Also notify API Gateway to blacklist the token
                                                gatewayTokenClient.blacklistToken(authHeader);
                                        } catch (Exception e) {
                                                log.error("Failed to blacklist token in API Gateway: {}",
                                                                e.getMessage());
                                                // Continue with logout even if API Gateway call fails
                                        }

                                        // Delete the refresh token for this user
                                        refreshTokenService.deleteByUserId(userId);

                                        return new SuccessResponse(
                                                        SuccessCode.LOGOUT_SUCCESS.getHttpStatus().value(),
                                                        SuccessCode.LOGOUT_SUCCESS.getMessage());
                                } else {
                                        return new ErrorResponse(
                                                        ErrorCode.UNAUTHORIZED.getHttpStatus().value(),
                                                        ErrorCode.UNAUTHORIZED.getMessage(),
                                                        "Token provided in header is invalid");
                                }
                        } catch (Exception e) {
                                log.error("Error during logout with token: {}", e.getMessage());
                                return new ErrorResponse(
                                                ErrorCode.UNAUTHORIZED.getHttpStatus().value(),
                                                ErrorCode.UNAUTHORIZED.getMessage(),
                                                "Error processing logout: " + e.getMessage());
                        }
                }

                // If no valid authorization header found, try regular logout
                return logout();
        }

        @Override
        public BaseResponse verifyEmail(String token) {
                boolean verified = verificationService.verifyEmail(token);

                if (verified) {
                        return new SuccessResponse(
                                        SuccessCode.EMAIL_VERIFIED.getHttpStatus().value(),
                                        SuccessCode.EMAIL_VERIFIED.getMessage());
                } else {
                        return new ErrorResponse(
                                        ErrorCode.EMAIL_VERIFICATION_FAILED.getHttpStatus().value(),
                                        ErrorCode.EMAIL_VERIFICATION_FAILED.getMessage(),
                                        "The verification link may be invalid or expired");
                }
        }

        @Override
        public BaseResponse forgotPassword(ForgotPasswordRequest forgotPasswordRequest) {
                String email = forgotPasswordRequest.getEmail();
                log.info("Password reset request for email: {}", email);

                // Validate email format and authenticity
                EmailValidationService.EmailValidationResult emailValidation = emailValidationService
                                .validateEmail(email);

                if (!emailValidation.isValid()) {
                        return new ErrorResponse(
                                        ErrorCode.INVALID_EMAIL.getHttpStatus().value(),
                                        ErrorCode.INVALID_EMAIL.getMessage(),
                                        emailValidation.getMessage());
                }

                // Find user by email - Check if email exists in database
                Optional<User> userOptional = userRepository.findByEmail(email);
                if (userOptional.isEmpty()) {
                        // Log attempt for security monitoring
                        log.warn("Password reset attempt for non-existent email: {}", email);

                        // Return success response for security reasons (don't reveal if email exists)
                        return new SuccessResponse(
                                        SuccessCode.PASSWORD_RESET_EMAIL_SENT.getHttpStatus().value(),
                                        SuccessCode.PASSWORD_RESET_EMAIL_SENT.getMessage(),
                                        null);
                }

                User user = userOptional.get();

                // Check if user is active
                if (Boolean.FALSE.equals(user.getIsActive())) {
                        return new ErrorResponse(
                                        ErrorCode.USER_INACTIVE.getHttpStatus().value(),
                                        ErrorCode.USER_INACTIVE.getMessage(),
                                        "Account has been deactivated. Please contact support.");
                }

                // Generate a new random password
                String newPassword = PasswordGeneratorUtil.generateRandomPassword();

                // Update user's password
                user.setPasswordHash(encoder.encode(newPassword));
                user.setUpdatedAt(Instant.now());
                userRepository.save(user);

                // Send email with the new password
                try {
                        // Email content (plain text for notification service)
                        String emailContent = String.format(
                                        "Hello %s,\n\n" +
                                                        "We have received a password reset request for your account. Your new password is:\n\n"
                                                        +
                                                        "%s\n\n" +
                                                        "Please log in with this new password and change it immediately after logging in.\n\n"
                                                        +
                                                        "If you did not request a password reset, please contact the administrator immediately.\n\n"
                                                        +
                                                        "Best regards,\n" +
                                                        "FR-ACS Team",
                                        user.getFullName(),
                                        newPassword);

                        // Send email via notification service
                        notificationService.sendEmailNotification(
                                        user.getId(),
                                        "FR-ACS Password Reset",
                                        emailContent);

                        log.info("Password reset completed and email sent for user: {}", email);
                        return new SuccessResponse(
                                        SuccessCode.PASSWORD_RESET.getHttpStatus().value(),
                                        SuccessCode.PASSWORD_RESET.getMessage());
                } catch (Exception e) {
                        // Log the error but don't expose it to user
                        log.error("Error sending password reset email for user: {}, error: {}", email, e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.EMAIL_SENDING_ERROR.getHttpStatus().value(),
                                        ErrorCode.EMAIL_SENDING_ERROR.getMessage(),
                                        "Unable to send password reset email");
                }
        }

        @Override
        public BaseResponse loginWithGoogle(GoogleLoginRequest googleLoginRequest) {
                try {
                        log.info("Google login attempt for email: {}", googleLoginRequest.getEmail());

                        // Verify Google ID token
                        var payload = googleOAuthService.verifyGoogleToken(googleLoginRequest.getGoogleToken());
                        if (payload == null) {
                                return new ErrorResponse(
                                                ErrorCode.UNAUTHORIZED.getHttpStatus().value(),
                                                "Invalid Google token",
                                                "Google token verification failed. Please try again.");
                        }

                        // Extract user info from Google token
                        String email = googleOAuthService.extractEmail(payload);
                        boolean emailVerified = googleOAuthService.isEmailVerified(payload);

                        if (!emailVerified) {
                                return new ErrorResponse(
                                                ErrorCode.EMAIL_NOT_VERIFIED.getHttpStatus().value(),
                                                "Google email not verified",
                                                "Please verify your email with Google first.");
                        }

                        // Find user by email (Google users use email as identifier)
                        Optional<User> userOpt = userRepository.findByEmail(email);

                        if (userOpt.isEmpty()) {
                                return new ErrorResponse(
                                                ErrorCode.USER_NOT_FOUND.getHttpStatus().value(),
                                                ErrorCode.USER_NOT_FOUND.getMessage(),
                                                "Google account not registered. Please register first.");
                        }

                        User user = userOpt.get();

                        // Check if the user is active
                        if (Boolean.FALSE.equals(user.getIsActive())) {
                                return new ErrorResponse(
                                                ErrorCode.USER_INACTIVE.getHttpStatus().value(),
                                                ErrorCode.USER_INACTIVE.getMessage(),
                                                "Your account has been deactivated. Please contact support for assistance.");
                        }

                        // For Google login, we trust Google's email verification
                        // Create user details directly without password authentication
                        List<String> roles = userRoleRepository.findByUserID(user).stream()
                                        .map(userRole -> "ROLE_" + userRole.getRoleID().getRoleName())
                                        .collect(Collectors.toList());

                        UserDetailsImpl userDetails = UserDetailsImpl.build(user, roles);

                        // Generate JWT token
                        String jwt = jwtUtils.generateJwtToken(userDetails);

                        // Create refresh token
                        String refreshToken = refreshTokenService.createRefreshToken(userDetails.getId()).getToken();

                        // Create successful authentication response
                        AuthResponse authResponse = new AuthResponse(
                                        jwt,
                                        refreshToken,
                                        userDetails.getUsername(),
                                        userDetails.getEmail(),
                                        roles);

                        // Log successful Google login with user details
                        logUserLogin(userDetails.getId(), userDetails.getUsername(), roles, authResponse);
                        log.info("Google login successful for user: {}", email);

                        return new SuccessResponse(
                                        SuccessCode.LOGIN_SUCCESS.getHttpStatus().value(),
                                        SuccessCode.LOGIN_SUCCESS.getMessage(),
                                        authResponse);

                } catch (Exception e) {
                        log.error("Google login failed for user: {}, error: {}", googleLoginRequest.getEmail(),
                                        e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.INTERNAL_ERROR.getHttpStatus().value(),
                                        "An unexpected error occurred. Please try again later.",
                                        "An unexpected error occurred. Please try again later.");
                }
        }

        @Override
        public BaseResponse registerWithGoogle(GoogleRegisterRequest googleRegisterRequest) {
                try {
                        log.info("Google registration attempt for email: {}", googleRegisterRequest.getEmail());

                        // Verify Google ID token
                        var payload = googleOAuthService.verifyGoogleToken(googleRegisterRequest.getGoogleToken());
                        if (payload == null) {
                                return new ErrorResponse(
                                                ErrorCode.UNAUTHORIZED.getHttpStatus().value(),
                                                "Invalid Google token",
                                                "Google token verification failed. Please try again.");
                        }

                        // Extract user info from Google token
                        String email = googleOAuthService.extractEmail(payload);
                        String fullName = googleOAuthService.extractFullName(payload);
                        boolean emailVerified = googleOAuthService.isEmailVerified(payload);

                        if (!emailVerified) {
                                return new ErrorResponse(
                                                ErrorCode.EMAIL_NOT_VERIFIED.getHttpStatus().value(),
                                                "Google email not verified",
                                                "Please verify your email with Google first.");
                        }

                        // Check if email already exists
                        if (userRepository.existsByEmail(email)) {
                                return new ErrorResponse(
                                                ErrorCode.EMAIL_ALREADY_EXISTS.getHttpStatus().value(),
                                                ErrorCode.EMAIL_ALREADY_EXISTS.getMessage(),
                                                "Email is already registered. Please try logging in.");
                        }

                        // Check if username already exists (if provided)
                        if (googleRegisterRequest.getUsername() != null &&
                                        !googleRegisterRequest.getUsername().trim().isEmpty() &&
                                        userRepository.existsByUsername(googleRegisterRequest.getUsername())) {
                                return new ErrorResponse(
                                                ErrorCode.USERNAME_ALREADY_EXISTS.getHttpStatus().value(),
                                                ErrorCode.USERNAME_ALREADY_EXISTS.getMessage(),
                                                "Please choose a different username");
                        }

                        // Validate phone number format if provided
                        if (googleRegisterRequest.getPhone() != null &&
                                        !googleRegisterRequest.getPhone().trim().isEmpty() &&
                                        !StringUtils.isValidPhone(googleRegisterRequest.getPhone())) {
                                return new ErrorResponse(
                                                ErrorCode.INVALID_PHONE.getHttpStatus().value(),
                                                ErrorCode.INVALID_PHONE.getMessage(),
                                                "Please enter a valid phone number (10-15 digits)");
                        }

                        // Find or create CUSTOMER role
                        Optional<Role> customerRoleOpt = roleRepository.findByRoleName("CUSTOMER");
                        Role userRole;
                        if (customerRoleOpt.isEmpty()) {
                                userRole = Role.builder()
                                                .roleName("CUSTOMER")
                                                .description("Customer role with limited access")
                                                .build();
                                roleRepository.save(userRole);
                        } else {
                                userRole = customerRoleOpt.get();
                        }

                        // Create new customer with provided information
                        Customer customer = Customer.builder()
                                        .companyName(googleRegisterRequest.getCompanyName())
                                        .address(googleRegisterRequest.getAddress())
                                        .phone(googleRegisterRequest.getPhone())
                                        .email(email) // Use email from Google token
                                        .representativeName(googleRegisterRequest.getRepresentativeName())
                                        .createdAt(Instant.now())
                                        .updatedAt(Instant.now())
                                        .isActive(true)
                                        .build();

                        // Save customer to database to auto-generate ID
                        customer = customerRepository.save(customer);

                        // Generate username if not provided
                        String username = googleRegisterRequest.getUsername();
                        if (username == null || username.trim().isEmpty()) {
                                // Generate username from email (part before @)
                                String baseUsername = email.split("@")[0];
                                username = baseUsername;

                                // Make sure username is unique
                                int counter = 1;
                                while (userRepository.existsByUsername(username)) {
                                        username = baseUsername + counter;
                                        counter++;
                                }
                        }

                        // Create new user account (no password needed for Google users)
                        User user = User.builder()
                                        .id(UUID.randomUUID())
                                        .username(username)
                                        .passwordHash(encoder.encode(PasswordGeneratorUtil.generateRandomPassword())) // Generate
                                                                                                                      // random
                                                                                                                      // password
                                                                                                                      // for
                                                                                                                      // security
                                        .email(email) // Use email from Google token
                                        .fullName(fullName) // Use full name from Google token
                                        .createdAt(Instant.now())
                                        .updatedAt(Instant.now())
                                        .isActive(true)
                                        .customerID(customer)
                                        .emailVerified(true) // Google emails are pre-verified
                                        .build();

                        userRepository.save(user);

                        UserRole ur = UserRole.builder()
                                        .userID(user)
                                        .roleID(userRole)
                                        .createdAt(Instant.now())
                                        .updatedAt(Instant.now())
                                        .build();
                        userRoleRepository.save(ur);

                        log.info("Google registration successful for email: {}", email);
                        return new SuccessResponse(
                                        SuccessCode.REGISTER_SUCCESS_With_VERIFY_EMAIL.getHttpStatus().value(),
                                        SuccessCode.REGISTER_SUCCESS_With_VERIFY_EMAIL.getMessage());

                } catch (Exception e) {
                        log.error("Google registration failed for email: {}, error: {}",
                                        googleRegisterRequest.getEmail(), e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.INTERNAL_ERROR.getHttpStatus().value(),
                                        "An unexpected error occurred. Please try again later.",
                                        "Registration failed due to internal error");
                }
        }

        @Override
        public BaseResponse handleGoogleCallback(GoogleCallbackRequest callbackRequest) {
                try {
                        log.info("Google OAuth callback for code: {}", callbackRequest.getCode());

                        // Exchange authorization code for access token and id_token
                        String idToken = googleOAuthService.exchangeCodeForIdToken(
                                        callbackRequest.getCode(),
                                        callbackRequest.getRedirectUri());

                        // Verify and decode the ID token
                        GoogleOAuthService.GoogleUserInfo userInfo = googleOAuthService.verifyIdToken(idToken);

                        if (userInfo == null) {
                                return new ErrorResponse(
                                                ErrorCode.UNAUTHORIZED.getHttpStatus().value(),
                                                "Invalid Google token",
                                                "Google authentication failed");
                        }

                        // Try to find existing user by email
                        Optional<User> userOpt = userRepository.findByEmail(userInfo.getEmail());

                        if (userOpt.isEmpty()) {
                                // User doesn't exist, return error with user info for registration
                                return new ErrorResponse(
                                                ErrorCode.USER_NOT_FOUND.getHttpStatus().value(),
                                                "Google account not registered. Please register first.",
                                                "User with email " + userInfo.getEmail()
                                                                + " not found. Registration required.");
                        }

                        User user = userOpt.get();

                        // Check if the user is active
                        if (Boolean.FALSE.equals(user.getIsActive())) {
                                return new ErrorResponse(
                                                ErrorCode.USER_INACTIVE.getHttpStatus().value(),
                                                ErrorCode.USER_INACTIVE.getMessage(),
                                                "Your account has been deactivated. Please contact support for assistance.");
                        }

                        // Create user details and generate tokens
                        List<String> roles = userRoleRepository.findByUserID(user).stream()
                                        .map(userRole -> "ROLE_" + userRole.getRoleID().getRoleName())
                                        .collect(Collectors.toList());

                        UserDetailsImpl userDetails = UserDetailsImpl.build(user, roles);

                        // Check if user has SECURITY_GUARD role, they must have a duty schedule at
                        // current time
                        if (roles.contains("ROLE_SECURITY_GUARD") || roles.contains("SECURITY_GUARD")) {
                                try {
                                        Object guardData = userService.getGuardByUserId(userDetails.getId());

                                        if (guardData instanceof java.util.Map<?, ?> guardMap) {
                                                Object personIdObj = guardMap.get("personId");
                                                if (personIdObj instanceof Integer personId) {
                                                        ApiResponse<?> scheduleResponse = accessManagementServiceClient
                                                                        .getCurrentControlPointForGuard(personId);

                                                        // If response is successful and data is null, it means no duty
                                                        // schedule
                                                        if (scheduleResponse.isSuccess()
                                                                        && scheduleResponse.getData() == null) {
                                                                log.warn("Security guard login denied: No active schedule found for person ID: {} (user ID: {})",
                                                                                personId, userDetails.getId());

                                                                // Log failed login due to no schedule
                                                                try {
                                                                        securityGuardLoginLogService.logFailedLogin(
                                                                                        personId,
                                                                                        userDetails.getId(),
                                                                                        "No active schedule found",
                                                                                        HttpRequestUtils.getClientIpAddress(),
                                                                                        HttpRequestUtils.getUserAgent());
                                                                } catch (Exception logException) {
                                                                        log.error("Error logging failed security guard login: {}",
                                                                                        logException.getMessage());
                                                                }

                                                                return new ErrorResponse(
                                                                                ErrorCode.FORBIDDEN.getHttpStatus()
                                                                                                .value(),
                                                                                "Access denied: You are not scheduled for duty at this time",
                                                                                "Security guards can only login during their scheduled shifts. Please check your work schedule.");
                                                        }
                                                }
                                        }
                                } catch (Exception e) {
                                        log.error("Error checking guard schedule for user: {} - {}",
                                                        userDetails.getUsername(), e.getMessage());
                                        // Allow login if there's an error calling service to avoid unnecessary blocking
                                }
                        }

                        // Generate JWT token
                        String jwt = jwtUtils.generateJwtToken(userDetails);

                        // Create refresh token
                        String refreshToken = refreshTokenService.createRefreshToken(userDetails.getId()).getToken();

                        // Create successful authentication response
                        AuthResponse authResponse = new AuthResponse(
                                        jwt,
                                        refreshToken,
                                        userDetails.getUsername(),
                                        userDetails.getEmail(),
                                        roles);

                        log.info("Google OAuth callback login successful for user: {}", userInfo.getEmail());
                        return new SuccessResponse(
                                        SuccessCode.LOGIN_SUCCESS.getHttpStatus().value(),
                                        SuccessCode.LOGIN_SUCCESS.getMessage(),
                                        authResponse);

                } catch (Exception e) {
                        log.error("Google OAuth callback failed: {}", e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.INTERNAL_ERROR.getHttpStatus().value(),
                                        "An unexpected error occurred. Please try again later.",
                                        "Google OAuth callback failed: " + e.getMessage());
                }
        }

        /**
         * Generates Google OAuth authorization URL for login or register
         */
        @Override
        public BaseResponse getGoogleOAuthUrl(String redirectUri, String flow) {
                try {
                        log.info("Generating Google OAuth URL for flow: {}", flow);

                        // Default redirect URI if not provided - match with Google Cloud Console setup
                        if (redirectUri == null || redirectUri.trim().isEmpty()) {
                                redirectUri = "https://api.fracs.tech/user-service/api/auth/google/callback";
                        }

                        // Generate state parameter for security - include flow info
                        String state = flow + "_" + UUID.randomUUID().toString();

                        // Build Google OAuth URL
                        String googleAuthUrl = "https://accounts.google.com/o/oauth2/v2/auth?" +
                                        "response_type=code&" +
                                        "client_id=" + googleOAuthService.getGoogleClientId() + "&" +
                                        "redirect_uri=" + java.net.URLEncoder.encode(redirectUri, "UTF-8") + "&" +
                                        "scope=openid email profile&" +
                                        "state=" + state + "&" +
                                        "prompt=select_account";

                        Map<String, String> response = Map.of(
                                        "authUrl", googleAuthUrl,
                                        "state", state,
                                        "redirectUri", redirectUri,
                                        "flow", flow);

                        return new SuccessResponse(
                                        200,
                                        "Google OAuth URL generated successfully",
                                        response);

                } catch (Exception e) {
                        log.error("Error generating Google OAuth URL: {}", e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.INTERNAL_ERROR.getHttpStatus().value(),
                                        "Failed to generate Google OAuth URL",
                                        e.getMessage());
                }
        }

        /**
         * Handles Google OAuth callback for both login and register flows
         */
        @Override
        public BaseResponse handleGoogleOAuthCallback(String code, String state, String error, String flow) {
                try {
                        log.info("Google OAuth callback received for flow: {}", flow);

                        // Check for error from Google
                        if (error != null && !error.isEmpty()) {
                                log.warn("Google OAuth error: {}", error);
                                return new ErrorResponse(
                                                400,
                                                "Google OAuth authentication failed",
                                                "Error from Google: " + error);
                        }

                        // Validate required parameters
                        if (code == null || code.trim().isEmpty()) {
                                return new ErrorResponse(
                                                400,
                                                "Missing authorization code",
                                                "Authorization code is required for OAuth callback");
                        }

                        if (state == null || state.trim().isEmpty()) {
                                return new ErrorResponse(
                                                400,
                                                "Missing state parameter",
                                                "State parameter is required for security");
                        }

                        // Extract flow from state if not provided
                        if (flow == null || flow.isEmpty()) {
                                if (state.startsWith("login_")) {
                                        flow = "login";
                                } else if (state.startsWith("register_")) {
                                        flow = "register";
                                } else {
                                        flow = "login"; // default
                                }
                        }

                        // Default redirect URI (should match what was used to get the code)
                        String redirectUri = "https://api.fracs.tech/user-service/api/auth/google/callback";

                        // Exchange code for ID token
                        String idToken = googleOAuthService.exchangeCodeForIdToken(code, redirectUri);
                        if (idToken == null) {
                                return new ErrorResponse(
                                                400,
                                                "Failed to exchange authorization code",
                                                "Could not get ID token from Google");
                        }

                        // Verify ID token and get user info
                        GoogleOAuthService.GoogleUserInfo userInfo = googleOAuthService.verifyIdToken(idToken);
                        if (userInfo == null) {
                                return new ErrorResponse(
                                                400,
                                                "Invalid Google ID token",
                                                "Could not verify token with Google");
                        }

                        // Handle based on flow type
                        if ("login".equals(flow)) {
                                return handleGoogleLogin(userInfo);
                        } else if ("register".equals(flow)) {
                                return handleGoogleRegisterCallback(userInfo);
                        } else {
                                return new ErrorResponse(
                                                400,
                                                "Invalid flow parameter",
                                                "Flow must be 'login' or 'register'");
                        }

                } catch (Exception e) {
                        log.error("Error handling Google OAuth callback: {}", e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.INTERNAL_ERROR.getHttpStatus().value(),
                                        "An unexpected error occurred during OAuth callback",
                                        e.getMessage());
                }
        }

        /**
         * Handles Google login for OAuth callback
         */
        private BaseResponse handleGoogleLogin(GoogleOAuthService.GoogleUserInfo userInfo) {
                try {
                        log.info("Processing Google login for email: {}", userInfo.getEmail());

                        // Check if user exists
                        Optional<User> existingUser = userRepository.findByEmail(userInfo.getEmail());
                        User user;

                        if (existingUser.isEmpty()) {
                                // User doesn't exist, register automatically with Google info
                                log.info("User not found, auto-registering with Google info for email: {}",
                                                userInfo.getEmail());

                                // Generate unique username from email
                                String baseUsername = userInfo.getEmail().split("@")[0];
                                String username = baseUsername;

                                // Make sure username is unique
                                int counter = 1;
                                while (userRepository.existsByUsername(username)) {
                                        username = baseUsername + counter;
                                        counter++;
                                }

                                RegisterCustomerRequest registerRequest = new RegisterCustomerRequest();
                                registerRequest.setUsername(username);
                                registerRequest.setEmail(userInfo.getEmail());
                                registerRequest.setFullName(userInfo.getName());

                                // Call registration function
                                BaseResponse registerResponse = registerWithGoogle(registerRequest);

                                // Check if registration was successful
                                if (!(registerResponse instanceof SuccessResponse)) {
                                        log.error("Auto-registration failed for Google user: {}", userInfo.getEmail());
                                        return new ErrorResponse(
                                                        ErrorCode.INTERNAL_ERROR.getHttpStatus().value(),
                                                        "Failed to auto-register Google account",
                                                        "Registration failed during Google login process");
                                }

                                // After successful registration, get the user
                                Optional<User> newUser = userRepository.findByEmail(userInfo.getEmail());
                                if (newUser.isEmpty()) {
                                        return new ErrorResponse(
                                                        ErrorCode.INTERNAL_ERROR.getHttpStatus().value(),
                                                        "Failed to retrieve registered user",
                                                        "User registration completed but user retrieval failed");
                                }
                                user = newUser.get();
                        } else {
                                user = existingUser.get();
                        }

                        // Check if account is active
                        if (!user.getIsActive()) {
                                return new ErrorResponse(
                                                ErrorCode.USER_INACTIVE.getHttpStatus().value(),
                                                ErrorCode.USER_INACTIVE.getMessage(),
                                                "Your account has been deactivated. Please contact support for assistance.");
                        }

                        // Generate tokens and login
                        List<String> roles = userRoleRepository.findByUserID(user).stream()
                                        .map(userRole -> "ROLE_" + userRole.getRoleID().getRoleName())
                                        .collect(Collectors.toList());

                        UserDetailsImpl userDetails = UserDetailsImpl.build(user, roles);

                        // Check if user has SECURITY_GUARD role, they must have a duty schedule at
                        // current time
                        if (roles.contains("ROLE_SECURITY_GUARD") || roles.contains("SECURITY_GUARD")) {
                                try {
                                        Object guardData = userService.getGuardByUserId(userDetails.getId());

                                        if (guardData instanceof java.util.Map<?, ?> guardMap) {
                                                Object personIdObj = guardMap.get("personId");
                                                if (personIdObj instanceof Integer personId) {
                                                        ApiResponse<?> scheduleResponse = accessManagementServiceClient
                                                                        .getCurrentControlPointForGuard(personId);

                                                        // If response is successful and data is null, it means no duty
                                                        // schedule
                                                        if (scheduleResponse.isSuccess()
                                                                        && scheduleResponse.getData() == null) {
                                                                log.warn("Security guard login denied: No active schedule found for person ID: {} (user ID: {})",
                                                                                personId, userDetails.getId());

                                                                // Log failed login due to no schedule
                                                                try {
                                                                        securityGuardLoginLogService.logFailedLogin(
                                                                                        personId,
                                                                                        userDetails.getId(),
                                                                                        "No active schedule found",
                                                                                        HttpRequestUtils.getClientIpAddress(),
                                                                                        HttpRequestUtils.getUserAgent());
                                                                } catch (Exception logException) {
                                                                        log.error("Error logging failed security guard login: {}",
                                                                                        logException.getMessage());
                                                                }

                                                                return new ErrorResponse(
                                                                                ErrorCode.FORBIDDEN.getHttpStatus()
                                                                                                .value(),
                                                                                "Access denied: You are not scheduled for duty at this time",
                                                                                "Security guards can only login during their scheduled shifts. Please check your work schedule.");
                                                        }
                                                }
                                        }
                                } catch (Exception e) {
                                        log.error("Error checking guard schedule for user: {} - {}",
                                                        userDetails.getUsername(), e.getMessage());
                                        // Allow login if there's an error calling service to avoid unnecessary blocking
                                }
                        }

                        String jwt = jwtUtils.generateJwtToken(userDetails);
                        String refreshToken = refreshTokenService.createRefreshToken(userDetails.getId()).getToken();

                        AuthResponse authResponse = new AuthResponse(
                                        jwt,
                                        refreshToken,
                                        userDetails.getUsername(),
                                        userDetails.getEmail(),
                                        roles);

                        log.info("Google OAuth login successful for user: {}", userInfo.getEmail());
                        return new SuccessResponse(
                                        SuccessCode.LOGIN_SUCCESS.getHttpStatus().value(),
                                        SuccessCode.LOGIN_SUCCESS.getMessage(),
                                        authResponse);

                } catch (Exception e) {
                        log.error("Error during Google OAuth login: {}", e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.INTERNAL_ERROR.getHttpStatus().value(),
                                        "Login failed",
                                        e.getMessage());
                }
        }

        /**
         * Handles Google register callback - returns user info for frontend to collect
         * additional data
         */
        private BaseResponse handleGoogleRegisterCallback(GoogleOAuthService.GoogleUserInfo userInfo) {
                try {
                        log.info("Processing Google register callback for email: {}", userInfo.getEmail());

                        // Check if user already exists
                        Optional<User> existingUser = userRepository.findByEmail(userInfo.getEmail());
                        if (existingUser.isPresent()) {
                                return new ErrorResponse(
                                                400,
                                                "Account already exists",
                                                "An account with this email already exists. Please login instead.");
                        }

                        // Return user info for frontend to collect additional data
                        RegisterCustomerRequest registerRequest = new RegisterCustomerRequest();
                        registerRequest.setEmail(userInfo.getEmail());
                        registerRequest.setFullName(userInfo.getName());
                        BaseResponse response = registerWithGoogle(registerRequest);

                        return new SuccessResponse(
                                        200,
                                        "User information retrieved from Google",
                                        response);

                } catch (Exception e) {
                        log.error("Error during Google OAuth register callback: {}", e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.INTERNAL_ERROR.getHttpStatus().value(),
                                        "Registration callback failed",
                                        e.getMessage());
                }
        }

        /**
         * Log successful user login with user details and response
         */
        private void logUserLogin(UUID userId, String username, List<String> roles, AuthResponse authResponse) {
                try {
                        // Get current user details from security context if available
                        String ipAddress = HttpRequestUtils.getClientIpAddress();
                        String userAgent = HttpRequestUtils.getUserAgent();

                        // Create detailed login message
                        String details = String.format("User '%s' logged in successfully with roles: %s",
                                        username, String.join(", ", roles));

                        // Create response summary for newValue (without sensitive token data)
                        String responseSummary = String.format(
                                        "Login successful - Username: %s, Email: %s, Roles: %s, Token generated: %s",
                                        authResponse.getUsername(),
                                        authResponse.getEmail(),
                                        String.join(", ", authResponse.getRoles()),
                                        authResponse.getToken() != null ? "Yes" : "No");

                        // Log to audit service directly
                        auditLogService.logActionWithDetails(
                                        userId,
                                        "USER_LOGIN",
                                        details,
                                        ipAddress,
                                        userAgent,
                                        "User",
                                        userId.toString(),
                                        null, // oldValue - no previous login state
                                        responseSummary, // newValue - login response details
                                        true, // success
                                        null // errorMessage
                        );

                } catch (Exception e) {
                        // Don't fail login if audit logging fails
                        log.error("Failed to log user login audit for user: {} - {}", username, e.getMessage());
                }
        }
}
