package com.fracs.user_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fracs.user_service.configs.exceptions.TokenRefreshException;
import com.fracs.user_service.repositories.IRefreshTokenRepository;
import com.fracs.user_service.repositories.IUserDeviceRepository;
import com.fracs.user_service.repositories.IUserRepository;
import com.fracs.user_service.repositories.IUserRoleRepository;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import vn.edu.fpt.model.entities.RefreshToken;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.entities.UserDevice;

class RefreshTokenServiceTest {

  @InjectMocks
  private RefreshTokenService refreshTokenService;

  @Mock
  private IRefreshTokenRepository refreshTokenRepository;

  @Mock
  private IUserRepository userRepository;

  @Mock
  private IUserDeviceRepository userDeviceRepository;

  @Mock
  private IUserRoleRepository userRoleRepository;

  @Mock
  private EntityManager entityManager;

  @Mock
  private DeviceInfoService deviceInfoService;

  @Mock
  private HttpServletRequest httpServletRequest;

  @Mock
  private ServletRequestAttributes servletRequestAttributes;

  private UUID userId;
  private User mockUser;
  private UserDevice mockUserDevice;
  private RefreshToken mockRefreshToken;
  private String tokenString;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    userId = UUID.randomUUID();
    tokenString = UUID.randomUUID().toString();

    // Set refresh token duration to 7 days (604800000 ms)
    ReflectionTestUtils.setField(refreshTokenService, "refreshTokenDurationMs", 604800000L);

    mockUser = User.builder()
        .id(userId)
        .username("testuser")
        .email("test@example.com")
        .fullName("Test User")
        .build();

    mockUserDevice = UserDevice.builder()
        .id(1L)
        .deviceIdentifier("test-device-fingerprint")
        .deviceDetails("Mozilla/5.0 Test Browser")
        .ipAddress("192.168.1.100")
        .user(mockUser)
        .build();

    mockRefreshToken = RefreshToken.builder()
        .id(1L)
        .token(tokenString)
        .user(mockUser)
        .userDevice(mockUserDevice)
        .expiryDate(Instant.now().plusSeconds(604800)) // 7 days from now
        .build();
  }

  @Test
  @DisplayName("Find refresh token by token string - Success")
  void testFindByToken_Success() {
    // Arrange
    when(refreshTokenRepository.findByToken(tokenString)).thenReturn(Optional.of(mockRefreshToken));

    // Act
    Optional<RefreshToken> result = refreshTokenService.findByToken(tokenString);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(mockRefreshToken, result.get());
    assertEquals(tokenString, result.get().getToken());
    verify(refreshTokenRepository).findByToken(tokenString);
  }

  @Test
  @DisplayName("Find refresh token by token string - Not found")
  void testFindByToken_NotFound() {
    // Arrange
    when(refreshTokenRepository.findByToken(tokenString)).thenReturn(Optional.empty());

    // Act
    Optional<RefreshToken> result = refreshTokenService.findByToken(tokenString);

    // Assert
    assertFalse(result.isPresent());
    verify(refreshTokenRepository).findByToken(tokenString);
  }

  @Test
  @DisplayName("Create refresh token - Success")
  void testCreateRefreshToken_Success() {
    // Arrange
    when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
    when(servletRequestAttributes.getRequest()).thenReturn(httpServletRequest);
    when(deviceInfoService.getCurrentOrCreateUserDevice(httpServletRequest, mockUser)).thenReturn(mockUserDevice);
    when(refreshTokenRepository.findByUserAndUserDevice(mockUser, mockUserDevice)).thenReturn(Optional.empty());
    when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(mockRefreshToken);

    // Mock RequestContextHolder
    RequestContextHolder.setRequestAttributes(servletRequestAttributes);

    // Act
    RefreshToken result = refreshTokenService.createRefreshToken(userId);

    // Assert
    assertNotNull(result);
    assertEquals(mockUser, result.getUser());
    assertEquals(mockUserDevice, result.getUserDevice());
    assertNotNull(result.getToken());
    assertNotNull(result.getExpiryDate());

    verify(userRepository).findById(userId);
    verify(deviceInfoService).getCurrentOrCreateUserDevice(httpServletRequest, mockUser);
    verify(refreshTokenRepository).findByUserAndUserDevice(mockUser, mockUserDevice);
    verify(refreshTokenRepository).save(any(RefreshToken.class));

    // Clean up
    RequestContextHolder.resetRequestAttributes();
  }

  @Test
  @DisplayName("Create refresh token - Replace existing token")
  void testCreateRefreshToken_ReplaceExistingToken() {
    // Arrange
    RefreshToken existingToken = RefreshToken.builder()
        .id(999L)
        .token("old-token")
        .user(mockUser)
        .userDevice(mockUserDevice)
        .expiryDate(Instant.now().plusSeconds(3600))
        .build();

    when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
    when(servletRequestAttributes.getRequest()).thenReturn(httpServletRequest);
    when(deviceInfoService.getCurrentOrCreateUserDevice(httpServletRequest, mockUser)).thenReturn(mockUserDevice);
    when(refreshTokenRepository.findByUserAndUserDevice(mockUser, mockUserDevice))
        .thenReturn(Optional.of(existingToken));
    when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(mockRefreshToken);

    RequestContextHolder.setRequestAttributes(servletRequestAttributes);

    // Act
    RefreshToken result = refreshTokenService.createRefreshToken(userId);

    // Assert
    assertNotNull(result);
    assertEquals(mockUser, result.getUser());
    assertEquals(mockUserDevice, result.getUserDevice());

    verify(userRepository).findById(userId);
    verify(refreshTokenRepository).findByUserAndUserDevice(mockUser, mockUserDevice);
    verify(refreshTokenRepository).delete(existingToken); // Existing token should be deleted
    verify(refreshTokenRepository).save(any(RefreshToken.class));

    RequestContextHolder.resetRequestAttributes();
  }

  @Test
  @DisplayName("Create refresh token - User not found")
  void testCreateRefreshToken_UserNotFound() {
    // Arrange
    when(userRepository.findById(userId)).thenReturn(Optional.empty());
    when(servletRequestAttributes.getRequest()).thenReturn(httpServletRequest);
    RequestContextHolder.setRequestAttributes(servletRequestAttributes);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      refreshTokenService.createRefreshToken(userId);
    });

    assertEquals("User not found with ID: " + userId, exception.getMessage());
    verify(userRepository).findById(userId);
    verifyNoInteractions(deviceInfoService);
    verifyNoInteractions(refreshTokenRepository);

    // Clean up
    RequestContextHolder.resetRequestAttributes();
  }

  @Test
  @DisplayName("Verify expiration - Token valid")
  void testVerifyExpiration_TokenValid() {
    // Arrange
    RefreshToken validToken = RefreshToken.builder()
        .id(1L)
        .token(tokenString)
        .user(mockUser)
        .userDevice(mockUserDevice)
        .expiryDate(Instant.now().plusSeconds(3600)) // 1 hour from now
        .build();

    // Act
    RefreshToken result = refreshTokenService.verifyExpiration(validToken);

    // Assert
    assertEquals(validToken, result);
    verifyNoInteractions(refreshTokenRepository); // Should not delete valid token
  }

  @Test
  @DisplayName("Verify expiration - Token expired")
  void testVerifyExpiration_TokenExpired() {
    // Arrange
    RefreshToken expiredToken = RefreshToken.builder()
        .id(1L)
        .token(tokenString)
        .user(mockUser)
        .userDevice(mockUserDevice)
        .expiryDate(Instant.now().minusSeconds(3600)) // 1 hour ago
        .build();

    // Act & Assert
    TokenRefreshException exception = assertThrows(TokenRefreshException.class, () -> {
      refreshTokenService.verifyExpiration(expiredToken);
    });

    assertTrue(exception.getMessage().contains("Refresh token has expired"));
    verify(refreshTokenRepository).delete(expiredToken);
  }

  @Test
  @DisplayName("Delete by user ID - Success")
  void testDeleteByUserId_Success() {
    // Arrange
    UserDevice userDevice1 = UserDevice.builder().id(1L).user(mockUser).build();
    UserDevice userDevice2 = UserDevice.builder().id(2L).user(mockUser).build();
    List<UserDevice> userDevices = Arrays.asList(userDevice1, userDevice2);

    when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
    when(userDeviceRepository.findByUser(mockUser)).thenReturn(userDevices);

    // Act
    assertDoesNotThrow(() -> {
      refreshTokenService.deleteByUserId(userId);
    });

    // Assert
    verify(userRepository).findById(userId);
    verify(refreshTokenRepository).deleteByUser(mockUser);
    verify(userDeviceRepository).findByUser(mockUser);
    verify(userDeviceRepository).deleteAll(userDevices);
    verify(entityManager).flush();

    // Verify that user roles are NOT touched during logout
    verifyNoInteractions(userRoleRepository);
  }

  @Test
  @DisplayName("Delete by user ID - User not found")
  void testDeleteByUserId_UserNotFound() {
    // Arrange
    when(userRepository.findById(userId)).thenReturn(Optional.empty());

    // Act
    assertDoesNotThrow(() -> {
      refreshTokenService.deleteByUserId(userId);
    });

    // Assert
    verify(userRepository).findById(userId);
    verifyNoInteractions(refreshTokenRepository);
    verifyNoInteractions(userDeviceRepository);
    verifyNoInteractions(userRoleRepository);
    verifyNoInteractions(entityManager);
  }

  @Test
  @DisplayName("Delete by user ID - No user devices")
  void testDeleteByUserId_NoUserDevices() {
    // Arrange
    when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
    when(userDeviceRepository.findByUser(mockUser)).thenReturn(Arrays.asList());

    // Act
    assertDoesNotThrow(() -> {
      refreshTokenService.deleteByUserId(userId);
    });

    // Assert
    verify(userRepository).findById(userId);
    verify(refreshTokenRepository).deleteByUser(mockUser);
    verify(userDeviceRepository).findByUser(mockUser);
    verify(userDeviceRepository, never()).deleteAll(any());
    verify(entityManager).flush();

    // Verify that user roles are NOT touched during logout
    verifyNoInteractions(userRoleRepository);
  }

  @Test
  @DisplayName("Delete by user ID - With user devices")
  void testDeleteByUserId_WithUserDevices() {
    // Arrange
    UserDevice userDevice = UserDevice.builder().id(1L).user(mockUser).build();
    List<UserDevice> userDevices = Arrays.asList(userDevice);

    when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
    when(userDeviceRepository.findByUser(mockUser)).thenReturn(userDevices);

    // Act
    assertDoesNotThrow(() -> {
      refreshTokenService.deleteByUserId(userId);
    });

    // Assert
    verify(userRepository).findById(userId);
    verify(refreshTokenRepository).deleteByUser(mockUser);
    verify(userDeviceRepository).findByUser(mockUser);
    verify(userDeviceRepository).deleteAll(userDevices);
    verify(entityManager).flush();

    // Verify that user roles are NOT touched during logout
    verifyNoInteractions(userRoleRepository);
  }

  @Test
  @DisplayName("Refresh token expiry calculation - Correct duration")
  void testRefreshTokenExpiryCalculation() {
    // Arrange
    when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
    when(servletRequestAttributes.getRequest()).thenReturn(httpServletRequest);
    when(deviceInfoService.getCurrentOrCreateUserDevice(httpServletRequest, mockUser)).thenReturn(mockUserDevice);
    when(refreshTokenRepository.findByUserAndUserDevice(mockUser, mockUserDevice)).thenReturn(Optional.empty());

    // Capture the saved refresh token
    when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> {
      RefreshToken token = invocation.getArgument(0);
      // Verify the expiry date is approximately 7 days from now
      Instant expectedExpiry = Instant.now().plusSeconds(604800); // 7 days
      assertTrue(token.getExpiryDate().isAfter(expectedExpiry.minusSeconds(5)));
      assertTrue(token.getExpiryDate().isBefore(expectedExpiry.plusSeconds(5)));
      return token;
    });

    RequestContextHolder.setRequestAttributes(servletRequestAttributes);

    // Act
    RefreshToken result = refreshTokenService.createRefreshToken(userId);

    // Assert
    assertNotNull(result);
    verify(refreshTokenRepository).save(any(RefreshToken.class));

    RequestContextHolder.resetRequestAttributes();
  }
}
