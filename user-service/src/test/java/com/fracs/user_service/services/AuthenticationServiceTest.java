package com.fracs.user_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.fracs.user_service.repositories.ICustomerRepository;
import com.fracs.user_service.repositories.IRoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.fracs.user_service.commons.enums.ErrorCode;
import com.fracs.user_service.commons.enums.SuccessCode;
import com.fracs.user_service.repositories.IUserRepository;
import com.fracs.user_service.repositories.IUserRoleRepository;
import com.fracs.user_service.utils.JwtUtils;
import com.fracs.user_service.utils.PasswordGeneratorUtil;
import com.fracs.user_service.utils.StringUtils;

import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.RefreshToken;
import vn.edu.fpt.model.entities.Role;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.requests.ForgotPasswordRequest;
import vn.edu.fpt.model.requests.LoginRequest;
import vn.edu.fpt.model.requests.RegisterCustomerRequest;
import vn.edu.fpt.model.requests.TokenRefreshRequest;
import vn.edu.fpt.model.responses.AuthResponse;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.SuccessResponse;
import vn.edu.fpt.model.responses.TokenRefreshResponse;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @InjectMocks
    private AuthenticationService authenticationService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private IUserRepository userRepository;

    @Mock
    private ICustomerRepository customerRepository;

    @Mock
    private IRoleRepository roleRepository;

    @Mock
    private IUserRoleRepository userRoleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;
    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    @Mock
    private VerificationService verificationService;

    @Mock
    private NotificationService notificationService;

    @Mock
    private EmailValidationService emailValidationService;

    private void setupValidEmailValidation(String email) {
        when(emailValidationService.validateEmail(email))
                .thenReturn(new EmailValidationService.EmailValidationResult(true, "Valid email", "VALID"));
    }

    private void setupInvalidEmailValidation(String email) {
        when(emailValidationService.validateEmail(email))
                .thenReturn(new EmailValidationService.EmailValidationResult(false, "Invalid email", "INVALID"));
    }

    private RegisterCustomerRequest createValidRegisterRequest() {
        RegisterCustomerRequest req = new RegisterCustomerRequest();
        req.setUsername("newuser");
        req.setPassword("Valid123!");
        req.setEmail("newuser@example.com");
        req.setFullName("Test User");
        req.setCompanyName("TestCompany");
        req.setPhone("0987654321");
        req.setAddress("123 Test St");
        req.setRepresentativeName("CEO Name");
        return req;
    }

    @Test
    void testRegister_Success() throws Exception {
        RegisterCustomerRequest req = createValidRegisterRequest();

        when(userRepository.existsByUsername(req.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);

        // Mock EmailValidationService
        setupValidEmailValidation(req.getEmail());

        assertTrue(StringUtils.isValidEmail(req.getEmail()));
        assertTrue(StringUtils.isValidPassword(req.getPassword()));
        assertTrue(StringUtils.isValidPhone(req.getPhone()));

        Role role = new Role();
        role.setRoleName("CUSTOMER");
        when(roleRepository.findByRoleName("CUSTOMER")).thenReturn(Optional.of(role));

        Customer savedCustomer = Customer.builder().id(1).companyName("TestCompany").build();
        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);

        when(passwordEncoder.encode(req.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doNothing().when(verificationService).sendVerificationEmail(any(User.class));

        BaseResponse response = authenticationService.register(req);

        assertTrue(response.isSuccess());
        assertEquals(SuccessCode.REGISTER_SUCCESS_With_VERIFY_EMAIL.getHttpStatus().value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Please check your email"));
    }

    @Test
    void testRegister_UsernameExists() {
        RegisterCustomerRequest req = createValidRegisterRequest();
        when(userRepository.existsByUsername(req.getUsername())).thenReturn(true);

        BaseResponse response = authenticationService.register(req);

        assertFalse(response.isSuccess());
        assertEquals(ErrorCode.USERNAME_ALREADY_EXISTS.getHttpStatus().value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Username is already taken"));
    }

    @Test
    void testRegister_EmailExists() {
        RegisterCustomerRequest req = createValidRegisterRequest();
        when(userRepository.existsByUsername(req.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(req.getEmail())).thenReturn(true);
        setupValidEmailValidation(req.getEmail());

        BaseResponse response = authenticationService.register(req);

        assertFalse(response.isSuccess());
        assertEquals(ErrorCode.EMAIL_ALREADY_EXISTS.getHttpStatus().value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Email is already in use"));
    }

    @Test
    void testRegister_InvalidEmail() {
        RegisterCustomerRequest req = createValidRegisterRequest();
        req.setEmail("invalid-email");
        when(userRepository.existsByUsername(req.getUsername())).thenReturn(false);
        setupInvalidEmailValidation(req.getEmail());

        BaseResponse response = authenticationService.register(req);

        assertFalse(response.isSuccess());
        assertEquals(ErrorCode.INVALID_EMAIL.getHttpStatus().value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Invalid email format"));
    }

    @Test
    void testRegister_InvalidPhone() {
        RegisterCustomerRequest req = createValidRegisterRequest();
        req.setPhone("abc");
        setupValidEmailValidation(req.getEmail());
        when(userRepository.existsByUsername(req.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);

        BaseResponse response = authenticationService.register(req);

        assertFalse(response.isSuccess());
        assertEquals(ErrorCode.INVALID_PHONE.getHttpStatus().value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Invalid phone number format"));
    }

    @Test
    void testRegister_WeakPassword() {
        RegisterCustomerRequest req = createValidRegisterRequest();
        req.setPassword("123");
        setupValidEmailValidation(req.getEmail());
        when(userRepository.existsByUsername(req.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);

        BaseResponse response = authenticationService.register(req);

        assertFalse(response.isSuccess());
        assertEquals(ErrorCode.INVALID_PASSWORD.getHttpStatus().value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Password must be 8-32 characters long"));
    }

    @Test
    void testForgotPassword_EmailNotExist() {
        String email = "notfound@example.com";
        ForgotPasswordRequest req = new ForgotPasswordRequest();
        req.setEmail(email);

        setupValidEmailValidation(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        BaseResponse response = authenticationService.forgotPassword(req);

        assertTrue(response.isSuccess());
        assertEquals(SuccessCode.PASSWORD_RESET_EMAIL_SENT.getHttpStatus().value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("If this email address is registered"));
    }

    @Test
    void testLogin_Success_EmailVerified() {
        LoginRequest req = new LoginRequest("validUser", "validPassword");

        User user = User.builder()
                .username("validUser")
                .email("valid@example.com")
                .emailVerified(true)
                .build();
        List<String> roles = List.of("ROLE_USER");
        UserDetailsImpl userDetails = UserDetailsImpl.build(user, roles);

        Authentication auth = mock(Authentication.class);

        when(auth.getPrincipal()).thenReturn(userDetails);
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(userRepository.findByUsername("validUser")).thenReturn(Optional.of(user));
        when(jwtUtils.generateJwtToken(userDetails)).thenReturn("jwt-token");
        when(refreshTokenService.createRefreshToken(any())).thenReturn(
                RefreshToken.builder().token("refresh-token").build());

        BaseResponse response = authenticationService.login(req);

        assertTrue(response.isSuccess());
        assertEquals(SuccessCode.LOGIN_SUCCESS.getHttpStatus().value(), response.getStatusCode());
        SuccessResponse successResponse = (SuccessResponse) response;
        AuthResponse authResp = (AuthResponse) successResponse.getData();
        assertEquals("jwt-token", authResp.getToken());
        assertEquals("refresh-token", authResp.getRefreshToken());
    }

    @Test
    void testLogin_EmailNotVerified() {
        LoginRequest req = new LoginRequest("user1", "password");

        User user = User.builder()
                .username("user1")
                .emailVerified(false)
                .build();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));

        BaseResponse response = authenticationService.login(req);

        assertFalse(response.isSuccess());
        assertEquals(ErrorCode.EMAIL_NOT_VERIFIED.getHttpStatus().value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Account not verified"));
    }

    @Test
    void testLogin_InvalidCredentials() {
        LoginRequest req = new LoginRequest("invalidUser", "wrongPass");

        // First mock the user exists, but then authentication fails
        User user = User.builder()
                .username("invalidUser")
                .email("test@example.com")
                .isActive(true)
                .emailVerified(true)
                .build();

        when(userRepository.findByUsername("invalidUser")).thenReturn(Optional.of(user));
        when(authenticationManager.authenticate(any()))
                .thenThrow(new RuntimeException("Authentication failed"));

        BaseResponse response = authenticationService.login(req);

        assertFalse(response.isSuccess());
        assertEquals(ErrorCode.INTERNAL_ERROR.getHttpStatus().value(), response.getStatusCode());
    }

    @Test
    void testLogin_UserNotFoundAfterAuthentication() {
        LoginRequest req = new LoginRequest("ghostUser", "somePass");

        // User not found from the beginning
        when(userRepository.findByUsername("ghostUser")).thenReturn(Optional.empty());

        BaseResponse response = authenticationService.login(req);

        assertFalse(response.isSuccess());
        assertEquals(ErrorCode.USER_NOT_FOUND.getHttpStatus().value(), response.getStatusCode());
    }

    @Test
    void refreshToken_validToken_shouldReturnNewAccessAndRefreshToken() {
        // Given
        UUID userId = UUID.randomUUID();
        String refreshTokenString = "valid-refresh-token";
        String newAccessToken = "new-access-token";
        String newRefreshTokenString = "new-refresh-token";
        User user = User.builder().id(userId).username("john_doe").build();

        RefreshToken oldRefreshToken = RefreshToken.builder()
                .token(refreshTokenString)
                .user(user)
                .expiryDate(Instant.now().plusSeconds(3600))
                .build();

        RefreshToken newRefreshToken = RefreshToken.builder()
                .token(newRefreshTokenString)
                .user(user)
                .expiryDate(Instant.now().plusSeconds(7200))
                .build();

        TokenRefreshRequest request = new TokenRefreshRequest(refreshTokenString);

        // When
        when(refreshTokenService.findByToken(refreshTokenString)).thenReturn(Optional.of(oldRefreshToken));
        when(refreshTokenService.verifyExpiration(oldRefreshToken)).thenReturn(oldRefreshToken);
        when(jwtUtils.generateTokenFromUsername(user.getUsername())).thenReturn(newAccessToken);
        when(refreshTokenService.createRefreshToken(userId)).thenReturn(newRefreshToken); // Then
        BaseResponse response = authenticationService.refreshToken(request);
        assertTrue(response.isSuccess());
        assertEquals(SuccessCode.TOKEN_REFRESHED.getHttpStatus().value(), response.getStatusCode());

        SuccessResponse successResponse = (SuccessResponse) response;
        TokenRefreshResponse refreshResponse = (TokenRefreshResponse) successResponse.getData();
        assertNotNull(refreshResponse);
        assertEquals(newAccessToken, refreshResponse.getAccessToken());
        assertEquals(newRefreshTokenString, refreshResponse.getRefreshToken());
    }

    @Test
    void refreshToken_tokenNotFound_shouldThrowRuntimeException() {
        // Given
        String invalidToken = "invalid-token";
        TokenRefreshRequest request = new TokenRefreshRequest(invalidToken);

        when(refreshTokenService.findByToken(invalidToken)).thenReturn(Optional.empty());

        // Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authenticationService.refreshToken(request));
        assertEquals(ErrorCode.REFRESH_TOKEN_NOT_FOUND.getMessage(), exception.getMessage());
    }

    @Test
    void refreshToken_expiredToken_shouldThrowRuntimeExceptionFromVerifyExpiration() {
        // Given
        String expiredToken = "expired-token";
        User user = User.builder().id(UUID.randomUUID()).username("expired_user").build();

        RefreshToken expiredRefreshToken = RefreshToken.builder()
                .token(expiredToken)
                .user(user)
                .expiryDate(Instant.now().minusSeconds(1000))
                .build();

        TokenRefreshRequest request = new TokenRefreshRequest(expiredToken);

        when(refreshTokenService.findByToken(expiredToken)).thenReturn(Optional.of(expiredRefreshToken));
        when(refreshTokenService.verifyExpiration(expiredRefreshToken))
                .thenThrow(new RuntimeException("Token expired"));

        // Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authenticationService.refreshToken(request));
        assertEquals("Token expired", exception.getMessage());
    }

    @Test
    void refreshToken_tokenValidButUserNull_shouldThrowNullPointerException() {
        // Given
        String token = "valid-token";
        RefreshToken refreshToken = RefreshToken.builder()
                .token(token)
                .user(null)
                .expiryDate(Instant.now().plusSeconds(1000))
                .build();

        TokenRefreshRequest request = new TokenRefreshRequest(token);

        when(refreshTokenService.findByToken(token)).thenReturn(Optional.of(refreshToken));
        when(refreshTokenService.verifyExpiration(refreshToken)).thenReturn(refreshToken);

        // Then
        assertThrows(NullPointerException.class, () -> authenticationService.refreshToken(request));
    }

    @Test
    void refreshToken_validTokenButCreateFails_shouldThrowException() {
        // Given
        UUID userId = UUID.randomUUID();
        String token = "valid-token";
        User user = User.builder().id(userId).username("john_doe").build();
        RefreshToken refreshToken = RefreshToken.builder()
                .token(token)
                .user(user)
                .expiryDate(Instant.now().plusSeconds(3600))
                .build();

        TokenRefreshRequest request = new TokenRefreshRequest(token);

        when(refreshTokenService.findByToken(token)).thenReturn(Optional.of(refreshToken));
        when(refreshTokenService.verifyExpiration(refreshToken)).thenReturn(refreshToken);
        when(jwtUtils.generateTokenFromUsername(user.getUsername())).thenReturn("new-access-token");
        when(refreshTokenService.createRefreshToken(userId)).thenThrow(new RuntimeException("DB error"));

        // Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authenticationService.refreshToken(request));
        assertEquals("DB error", exception.getMessage());
    }

    @Test
    void forgotPassword_invalidEmailFormat_shouldReturnBadRequest() {
        ForgotPasswordRequest request = new ForgotPasswordRequest("invalid-email");

        setupInvalidEmailValidation("invalid-email");

        BaseResponse response = authenticationService.forgotPassword(request);

        assertFalse(response.isSuccess());
        assertEquals(ErrorCode.INVALID_EMAIL.getHttpStatus().value(), response.getStatusCode());
        assertEquals(ErrorCode.INVALID_EMAIL.getMessage(), response.getMessage());
    }

    @Test
    void forgotPassword_emailNotFound_shouldReturnOkForSecurity() {
        String email = "notfound@example.com";
        ForgotPasswordRequest request = new ForgotPasswordRequest(email);

        setupValidEmailValidation(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        BaseResponse response = authenticationService.forgotPassword(request);

        assertTrue(response.isSuccess());
        assertEquals(SuccessCode.PASSWORD_RESET_EMAIL_SENT.getHttpStatus().value(), response.getStatusCode());
        assertEquals(SuccessCode.PASSWORD_RESET_EMAIL_SENT.getMessage(), response.getMessage());
    }

    @Test
    void forgotPassword_successfulResetAndEmailSent_shouldReturnOk() {
        String email = "user@example.com";
        ForgotPasswordRequest request = new ForgotPasswordRequest(email);
        User user = User.builder().id(UUID.randomUUID()).email(email).fullName("John Doe").build();
        String generatedPassword = "NewPass123@";

        setupValidEmailValidation(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(anyString())).thenReturn("hashed-password");

        try (MockedStatic<PasswordGeneratorUtil> passwordUtil = mockStatic(PasswordGeneratorUtil.class)) {
            passwordUtil.when(PasswordGeneratorUtil::generateRandomPassword).thenReturn(generatedPassword);

            BaseResponse response = authenticationService.forgotPassword(request);

            verify(userRepository).save(argThat(savedUser -> savedUser.getPasswordHash().equals("hashed-password")));
            verify(notificationService).sendEmailNotification(eq(user.getId()), eq("FR-ACS Password Reset"),
                    contains(generatedPassword));
            assertTrue(response.isSuccess());
            assertEquals(SuccessCode.PASSWORD_RESET.getHttpStatus().value(), response.getStatusCode());
            assertEquals(SuccessCode.PASSWORD_RESET.getMessage(), response.getMessage());
        }
    }

    @Test
    void forgotPassword_emailSendFails_shouldReturnInternalServerError() {
        String email = "user@example.com";
        ForgotPasswordRequest request = new ForgotPasswordRequest(email);
        User user = User.builder().id(UUID.randomUUID()).email(email).fullName("John Doe").build();
        String generatedPassword = "FailMail123@";

        setupValidEmailValidation(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(anyString())).thenReturn("hashed-password");

        try (MockedStatic<PasswordGeneratorUtil> passwordUtil = mockStatic(PasswordGeneratorUtil.class)) {
            passwordUtil.when(PasswordGeneratorUtil::generateRandomPassword).thenReturn(generatedPassword);

            doThrow(new RuntimeException("Mail server error"))
                    .when(notificationService).sendEmailNotification(anyString(), anyString(), anyString());

            BaseResponse response = authenticationService.forgotPassword(request);

            assertFalse(response.isSuccess());
            assertEquals(ErrorCode.EMAIL_SENDING_ERROR.getHttpStatus().value(), response.getStatusCode());
            assertEquals(ErrorCode.EMAIL_SENDING_ERROR.getMessage(), response.getMessage());
        }
    }

    @Test
    void forgotPassword_shouldHashAndSavePasswordCorrectly() {
        String email = "user@example.com";
        User user = User.builder().id(UUID.randomUUID()).email(email).fullName("Tester").build();
        String plainPassword = "RandomPass1@";
        String encodedPassword = "encoded-password";

        setupValidEmailValidation(email);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(plainPassword)).thenReturn(encodedPassword);

        try (MockedStatic<PasswordGeneratorUtil> passwordUtil = mockStatic(PasswordGeneratorUtil.class)) {
            passwordUtil.when(PasswordGeneratorUtil::generateRandomPassword).thenReturn(plainPassword);

            authenticationService.forgotPassword(new ForgotPasswordRequest(email));

            verify(userRepository).save(argThat(savedUser -> savedUser.getPasswordHash().equals(encodedPassword)));
        }
    }

    @Test
    void forgotPassword_emailShouldContainFullNameAndPassword() {
        String email = "abc@example.com";
        String fullName = "Alice";
        String newPassword = "Test123@";
        User user = User.builder().id(UUID.randomUUID()).email(email).fullName(fullName).build();

        setupValidEmailValidation(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(anyString())).thenReturn("hashed-password");

        try (MockedStatic<PasswordGeneratorUtil> passwordUtil = mockStatic(PasswordGeneratorUtil.class)) {
            passwordUtil.when(PasswordGeneratorUtil::generateRandomPassword).thenReturn(newPassword);

            authenticationService.forgotPassword(new ForgotPasswordRequest(email));

            verify(notificationService).sendEmailNotification(eq(user.getId()), anyString(),
                    argThat(html -> html.contains(fullName) && html.contains(newPassword)));
        }
    }

}
