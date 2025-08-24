package com.fracs.user_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.fracs.user_service.repositories.ICustomerRepository;
import com.fracs.user_service.repositories.IRoleRepository;
import com.fracs.user_service.repositories.IUserRepository;
import com.fracs.user_service.repositories.IUserRoleRepository;

import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.Role;
import vn.edu.fpt.model.requests.RegisterSalerRequest;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;

class AdminServiceTest {
    @InjectMocks
    private AdminService adminService;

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
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private RegisterSalerRequest createValidRequest() {
        RegisterSalerRequest req = new RegisterSalerRequest();
        req.setEmail("john@gmail.com");
        req.setFullName("John Doe");
        return req;
    }

    @Test
    void testRegisterSaler_Success() {
        RegisterSalerRequest req = createValidRequest();

        // Mock valid cases - no need to check username exists as it will be generated
        when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(false); // Generated username not duplicate
        when(roleRepository.findByRoleName("SALE"))
                .thenReturn(Optional.of(Role.builder().id(Integer.valueOf(1)).roleName("SALE").build()));
        when(customerRepository.save(any())).thenAnswer(inv -> {
            Customer c = inv.getArgument(0);
            c.setId(Integer.valueOf(100));
            return c;
        });
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        doNothing().when(notificationService).sendEmailNotification(any(java.util.UUID.class), anyString(),
                anyString());

        BaseResponse response = adminService.registerSaler(req);

        assertEquals(200, response.getStatusCode());
        assertTrue(response.getMessage().contains("successful"));

        // Verify that username generation and password generation occurred
        verify(userRepository).existsByUsername(anyString()); // Username uniqueness check
        verify(passwordEncoder).encode(anyString()); // Password encoding
        verify(notificationService).sendEmailNotification(any(java.util.UUID.class), anyString(), anyString()); // Email
                                                                                                                // notification
    }

    @Test
    void testRegisterSaler_UsernameGenerationWithSuffix() {
        RegisterSalerRequest req = createValidRequest();

        // Mock email validation passes
        when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);

        // Mock username collision - first generated username exists, second one doesn't
        when(userRepository.existsByUsername("john"))
                .thenReturn(true); // First generated username exists
        when(userRepository.existsByUsername("john1"))
                .thenReturn(false); // Username with suffix doesn't exist

        when(roleRepository.findByRoleName("SALE"))
                .thenReturn(Optional.of(Role.builder().id(Integer.valueOf(1)).roleName("SALE").build()));
        when(customerRepository.save(any())).thenAnswer(inv -> {
            Customer c = inv.getArgument(0);
            c.setId(Integer.valueOf(100));
            return c;
        });
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        doNothing().when(notificationService).sendEmailNotification(any(java.util.UUID.class), anyString(),
                anyString());

        BaseResponse response = adminService.registerSaler(req);

        assertEquals(200, response.getStatusCode());
        assertTrue(response.getMessage().contains("successful"));

        // Verify that username uniqueness check happened multiple times
        verify(userRepository).existsByUsername("john");
        verify(userRepository).existsByUsername("john1");
    }

    @Test
    void testRegisterSaler_InvalidEmail() {
        RegisterSalerRequest req = createValidRequest();
        req.setEmail("invalid-email");

        BaseResponse response = adminService.registerSaler(req);

        assertEquals(400, response.getStatusCode());
        assertTrue(response.getMessage().contains("Error: Invalid email format!"));
    }

    @Test
    void testRegisterSaler_EmailExists() {
        RegisterSalerRequest req = createValidRequest();
        req.setEmail("john@example.com");

        when(userRepository.existsByEmail(req.getEmail())).thenReturn(true);

        BaseResponse response = adminService.registerSaler(req);

        assertTrue(response instanceof ErrorResponse);
        assertTrue(((ErrorResponse) response).getMessage().contains("Error: Email is already in use!"));
    }

    @Test
    void testRegisterSaler_RoleNotFound() {
        RegisterSalerRequest req = createValidRequest();
        when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);
        when(roleRepository.findByRoleName("SALE")).thenReturn(Optional.empty());

        BaseResponse response = adminService.registerSaler(req);

        assertTrue(response instanceof ErrorResponse);
        assertTrue(((ErrorResponse) response).getMessage().contains("Error: SALE role not found!"));
    }

    @Test
    void testRegisterSaler_CannotGenerateUsernameFromInvalidEmail() {
        RegisterSalerRequest req = createValidRequest();
        req.setEmail("invalid-email-format");

        BaseResponse response = adminService.registerSaler(req);

        assertTrue(response instanceof ErrorResponse);
        assertTrue(((ErrorResponse) response).getMessage().contains("Error: Invalid email format!"));
    }

    @Test
    void testRegisterSaler_EmailNotificationFailsButRegistrationSucceeds() {
        RegisterSalerRequest req = createValidRequest();

        // Mock valid cases
        when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(roleRepository.findByRoleName("SALE"))
                .thenReturn(Optional.of(Role.builder().id(Integer.valueOf(1)).roleName("SALE").build()));
        when(customerRepository.save(any())).thenAnswer(inv -> {
            Customer c = inv.getArgument(0);
            c.setId(Integer.valueOf(100));
            return c;
        });
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");

        // Mock notification service to throw exception
        doThrow(new RuntimeException("Email service down")).when(notificationService)
                .sendEmailNotification(any(java.util.UUID.class), anyString(), anyString());

        BaseResponse response = adminService.registerSaler(req);

        // Registration should still succeed even if email notification fails
        assertEquals(200, response.getStatusCode());
        assertTrue(response.getMessage().contains("successful"));
    }

}