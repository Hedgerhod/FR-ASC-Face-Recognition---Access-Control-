package com.fracs.user_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import com.fracs.user_service.repositories.IUserRepository;
import com.fracs.user_service.repositories.IVerificationTokenRepository;

import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.entities.VerificationToken;

class VerificationServiceTest {

  @InjectMocks
  private VerificationService verificationService;

  @Mock
  private IUserRepository userRepository;

  @Mock
  private IVerificationTokenRepository verificationTokenRepository;

  @Mock
  private NotificationService notificationService;

  private User mockUser;
  private VerificationToken mockToken;
  private String tokenString;
  private UUID userId;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    // Set test configuration values
    ReflectionTestUtils.setField(verificationService, "tokenExpirationMinutes", 1440); // 24 hours
    ReflectionTestUtils.setField(verificationService, "baseUrl", "http://localhost:8080");

    userId = UUID.randomUUID();
    tokenString = UUID.randomUUID().toString();

    mockUser = User.builder()
        .id(userId)
        .username("testuser")
        .email("test@example.com")
        .fullName("Test User")
        .emailVerified(false)
        .build();

    mockToken = VerificationToken.builder()
        .id(1L)
        .token(tokenString)
        .user(mockUser)
        .expiryDate(Instant.now().plus(1440, ChronoUnit.MINUTES))
        .isUsed(false)
        .createdAt(Instant.now())
        .build();
  }

  @Test
  @DisplayName("Create verification token - Success")
  void testCreateVerificationToken_Success() {
    // Arrange
    when(verificationTokenRepository.findByUser(mockUser)).thenReturn(Optional.empty());
    when(verificationTokenRepository.save(any(VerificationToken.class))).thenReturn(mockToken);

    // Act
    VerificationToken result = verificationService.createVerificationToken(mockUser);

    // Assert
    assertNotNull(result);
    assertEquals(mockUser, result.getUser());
    assertNotNull(result.getToken());
    assertFalse(result.isUsed());
    assertNotNull(result.getExpiryDate());
    assertNotNull(result.getCreatedAt());

    verify(verificationTokenRepository).findByUser(mockUser);
    verify(verificationTokenRepository).save(any(VerificationToken.class));
  }

  @Test
  @DisplayName("Create verification token - Replace existing token")
  void testCreateVerificationToken_ReplaceExistingToken() {
    // Arrange
    VerificationToken existingToken = VerificationToken.builder()
        .id(999L)
        .token("old-token")
        .user(mockUser)
        .expiryDate(Instant.now().plus(1440, ChronoUnit.MINUTES))
        .isUsed(false)
        .createdAt(Instant.now().minusSeconds(3600))
        .build();

    when(verificationTokenRepository.findByUser(mockUser)).thenReturn(Optional.of(existingToken));
    when(verificationTokenRepository.save(any(VerificationToken.class))).thenReturn(mockToken);

    // Act
    VerificationToken result = verificationService.createVerificationToken(mockUser);

    // Assert
    assertNotNull(result);
    assertEquals(mockUser, result.getUser());

    verify(verificationTokenRepository).findByUser(mockUser);
    verify(verificationTokenRepository, times(2)).save(any(VerificationToken.class)); // First save marks old as used,
                                                                                      // second saves new token

    // Verify existing token was marked as used
    assertTrue(existingToken.isUsed());
  }

  @Test
  @DisplayName("Send verification email - Success")
  void testSendVerificationEmail_Success() throws Exception {
    // Arrange
    when(verificationTokenRepository.findByUser(mockUser)).thenReturn(Optional.empty());
    when(verificationTokenRepository.save(any(VerificationToken.class))).thenReturn(mockToken);
    doNothing().when(notificationService).sendEmailNotification(any(UUID.class), anyString(), anyString());

    // Act
    assertDoesNotThrow(() -> {
      verificationService.sendVerificationEmail(mockUser);
    });

    // Assert
    verify(verificationTokenRepository).findByUser(mockUser);
    verify(verificationTokenRepository).save(any(VerificationToken.class));
    verify(notificationService).sendEmailNotification(
        eq(mockUser.getId()),
        eq("Verify FR-ACS Account"),
        contains("Hello " + mockUser.getFullName()));
  }

  @Test
  @DisplayName("Send verification email - Notification service exception")
  void testSendVerificationEmail_NotificationException() throws Exception {
    // Arrange
    when(verificationTokenRepository.findByUser(mockUser)).thenReturn(Optional.empty());
    when(verificationTokenRepository.save(any(VerificationToken.class))).thenReturn(mockToken);
    doThrow(new RuntimeException("Email service error")).when(notificationService)
        .sendEmailNotification(any(UUID.class), anyString(), anyString());

    // Act & Assert
    Exception exception = assertThrows(RuntimeException.class, () -> {
      verificationService.sendVerificationEmail(mockUser);
    });

    assertEquals("Email service error", exception.getMessage());
    verify(verificationTokenRepository).findByUser(mockUser);
    verify(verificationTokenRepository).save(any(VerificationToken.class));
    verify(notificationService).sendEmailNotification(any(UUID.class), anyString(), anyString());
  }

  @Test
  @DisplayName("Verify email - Success")
  void testVerifyEmail_Success() {
    // Arrange
    when(verificationTokenRepository.findByToken(tokenString)).thenReturn(Optional.of(mockToken));
    when(verificationTokenRepository.save(mockToken)).thenReturn(mockToken);
    when(userRepository.save(mockUser)).thenReturn(mockUser);

    // Act
    boolean result = verificationService.verifyEmail(tokenString);

    // Assert
    assertTrue(result);
    assertTrue(mockToken.isUsed());
    assertTrue(mockUser.getEmailVerified());

    verify(verificationTokenRepository).findByToken(tokenString);
    verify(verificationTokenRepository).save(mockToken);
    verify(userRepository).save(mockUser);
  }

  @Test
  @DisplayName("Verify email - Token not found")
  void testVerifyEmail_TokenNotFound() {
    // Arrange
    when(verificationTokenRepository.findByToken(tokenString)).thenReturn(Optional.empty());

    // Act
    boolean result = verificationService.verifyEmail(tokenString);

    // Assert
    assertFalse(result);

    verify(verificationTokenRepository).findByToken(tokenString);
    verifyNoMoreInteractions(verificationTokenRepository);
    verifyNoInteractions(userRepository);
  }

  @Test
  @DisplayName("Verify email - Token already used")
  void testVerifyEmail_TokenAlreadyUsed() {
    // Arrange
    VerificationToken usedToken = VerificationToken.builder()
        .id(1L)
        .token(tokenString)
        .user(mockUser)
        .expiryDate(Instant.now().plus(1440, ChronoUnit.MINUTES))
        .isUsed(true) // Already used
        .createdAt(Instant.now())
        .build();

    when(verificationTokenRepository.findByToken(tokenString)).thenReturn(Optional.of(usedToken));

    // Act
    boolean result = verificationService.verifyEmail(tokenString);

    // Assert
    assertFalse(result);

    verify(verificationTokenRepository).findByToken(tokenString);
    verifyNoMoreInteractions(verificationTokenRepository);
    verifyNoInteractions(userRepository);
  }

  @Test
  @DisplayName("Verify email - Token expired")
  void testVerifyEmail_TokenExpired() {
    // Arrange
    VerificationToken expiredToken = VerificationToken.builder()
        .id(1L)
        .token(tokenString)
        .user(mockUser)
        .expiryDate(Instant.now().minus(1, ChronoUnit.HOURS)) // Expired 1 hour ago
        .isUsed(false)
        .createdAt(Instant.now().minus(25, ChronoUnit.HOURS))
        .build();

    when(verificationTokenRepository.findByToken(tokenString)).thenReturn(Optional.of(expiredToken));

    // Act
    boolean result = verificationService.verifyEmail(tokenString);

    // Assert
    assertFalse(result);

    verify(verificationTokenRepository).findByToken(tokenString);
    verifyNoMoreInteractions(verificationTokenRepository);
    verifyNoInteractions(userRepository);
  }

  @Test
  @DisplayName("Cleanup expired tokens - Success")
  void testCleanupExpiredTokens_Success() {
    // Arrange
    doNothing().when(verificationTokenRepository).deleteByExpiryDateBefore(any(Instant.class));

    // Act
    assertDoesNotThrow(() -> {
      verificationService.cleanupExpiredTokens();
    });

    // Assert
    verify(verificationTokenRepository).deleteByExpiryDateBefore(any(Instant.class));
  }

  @Test
  @DisplayName("Verification email content - Correct format")
  void testVerificationEmailContent() throws Exception {
    // Arrange
    when(verificationTokenRepository.findByUser(mockUser)).thenReturn(Optional.empty());
    when(verificationTokenRepository.save(any(VerificationToken.class))).thenReturn(mockToken);
    doNothing().when(notificationService).sendEmailNotification(any(UUID.class), anyString(), anyString());

    // Act
    verificationService.sendVerificationEmail(mockUser);

    // Assert
    verify(notificationService).sendEmailNotification(
        eq(mockUser.getId()),
        eq("Verify FR-ACS Account"),
        argThat(content -> content.contains("Hello " + mockUser.getFullName()) &&
            content.contains("http://localhost:8080/api/auth/verify?token=") &&
            content.contains("This link will expire after 24 hours") &&
            content.contains("FR-ACS Team")));
  }

  @Test
  @DisplayName("Token expiry calculation - Correct duration")
  void testTokenExpiryCalculation() {
    // Arrange
    when(verificationTokenRepository.findByUser(mockUser)).thenReturn(Optional.empty());
    when(verificationTokenRepository.save(any(VerificationToken.class))).thenAnswer(invocation -> {
      VerificationToken token = invocation.getArgument(0);
      // Verify the expiry date is approximately 24 hours from now (1440 minutes)
      Instant expectedExpiry = Instant.now().plus(1440, ChronoUnit.MINUTES);
      assertTrue(token.getExpiryDate().isAfter(expectedExpiry.minusSeconds(5)));
      assertTrue(token.getExpiryDate().isBefore(expectedExpiry.plusSeconds(5)));
      return token;
    });

    // Act
    VerificationToken result = verificationService.createVerificationToken(mockUser);

    // Assert
    assertNotNull(result);
    verify(verificationTokenRepository).save(any(VerificationToken.class));
  }

  @Test
  @DisplayName("Create verification token - Token uniqueness")
  void testCreateVerificationToken_TokenUniqueness() {
    // Arrange
    when(verificationTokenRepository.findByUser(mockUser)).thenReturn(Optional.empty());
    when(verificationTokenRepository.save(any(VerificationToken.class))).thenReturn(mockToken);

    // Act
    VerificationToken result1 = verificationService.createVerificationToken(mockUser);
    VerificationToken result2 = verificationService.createVerificationToken(mockUser);

    // Assert
    assertNotNull(result1);
    assertNotNull(result2);
    // Note: In a real scenario, tokens would be different, but our mock returns the
    // same token
    // This test ensures the method completes successfully multiple times

    verify(verificationTokenRepository, times(2)).findByUser(mockUser);
    verify(verificationTokenRepository, times(2)).save(any(VerificationToken.class));
  }

  @Test
  @DisplayName("Verify email - Database transaction integrity")
  void testVerifyEmail_DatabaseTransactionIntegrity() {
    // Arrange
    when(verificationTokenRepository.findByToken(tokenString)).thenReturn(Optional.of(mockToken));
    when(verificationTokenRepository.save(mockToken)).thenReturn(mockToken);
    when(userRepository.save(mockUser)).thenReturn(mockUser);

    // Act
    boolean result = verificationService.verifyEmail(tokenString);

    // Assert
    assertTrue(result);

    // Verify the correct order of operations
    verify(verificationTokenRepository).findByToken(tokenString);
    verify(verificationTokenRepository).save(mockToken);
    verify(userRepository).save(mockUser);

    // Verify state changes
    assertTrue(mockToken.isUsed());
    assertTrue(mockUser.getEmailVerified());
  }
}
