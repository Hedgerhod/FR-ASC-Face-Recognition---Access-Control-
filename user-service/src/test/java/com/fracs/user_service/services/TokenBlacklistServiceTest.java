package com.fracs.user_service.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

@SuppressWarnings("unchecked")
class TokenBlacklistServiceTest {

  @InjectMocks
  private TokenBlacklistService tokenBlacklistService;

  private String testToken;
  private String anotherToken;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    testToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.test.token";
    anotherToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.another.token";

    // Set JWT expiration to 1 hour (3600000 ms) for testing
    ReflectionTestUtils.setField(tokenBlacklistService, "jwtExpirationMs", 3600000);

    // Clear any existing blacklisted tokens
    ConcurrentHashMap<String, Instant> blacklistedTokens = new ConcurrentHashMap<>();
    ReflectionTestUtils.setField(tokenBlacklistService, "blacklistedTokens", blacklistedTokens);
  }

  @Test
  @DisplayName("Blacklist token - Success")
  void testBlacklistToken_Success() {
    // Act
    tokenBlacklistService.blacklistToken(testToken);

    // Assert
    assertTrue(tokenBlacklistService.isBlacklisted(testToken));
  }

  @Test
  @DisplayName("Blacklist multiple tokens - Success")
  void testBlacklistMultipleTokens_Success() {
    // Act
    tokenBlacklistService.blacklistToken(testToken);
    tokenBlacklistService.blacklistToken(anotherToken);

    // Assert
    assertTrue(tokenBlacklistService.isBlacklisted(testToken));
    assertTrue(tokenBlacklistService.isBlacklisted(anotherToken));
  }

  @Test
  @DisplayName("Is blacklisted - Token not blacklisted")
  void testIsBlacklisted_TokenNotBlacklisted() {
    // Act & Assert
    assertFalse(tokenBlacklistService.isBlacklisted(testToken));
  }

  @Test
  @DisplayName("Is blacklisted - Token is blacklisted")
  void testIsBlacklisted_TokenIsBlacklisted() {
    // Arrange
    tokenBlacklistService.blacklistToken(testToken);

    // Act & Assert
    assertTrue(tokenBlacklistService.isBlacklisted(testToken));
  }

  @Test
  @DisplayName("Blacklist token - Same token multiple times")
  void testBlacklistToken_SameTokenMultipleTimes() {
    // Act
    tokenBlacklistService.blacklistToken(testToken);
    tokenBlacklistService.blacklistToken(testToken);
    tokenBlacklistService.blacklistToken(testToken);

    // Assert
    assertTrue(tokenBlacklistService.isBlacklisted(testToken));

    // Verify the internal map has only one entry for this token
    ConcurrentHashMap<String, Instant> blacklistedTokens = (ConcurrentHashMap<String, Instant>) ReflectionTestUtils
        .getField(tokenBlacklistService, "blacklistedTokens");
    assertEquals(1, blacklistedTokens.size());
    assertTrue(blacklistedTokens.containsKey(testToken));
  }

  @Test
  @DisplayName("Blacklist token - Null token")
  void testBlacklistToken_NullToken() {
    // Act & Assert - Should handle null gracefully or throw exception
    assertThrows(NullPointerException.class, () -> {
      tokenBlacklistService.blacklistToken(null);
    });
  }

  @Test
  @DisplayName("Blacklist token - Empty token")
  void testBlacklistToken_EmptyToken() {
    // Arrange
    String emptyToken = "";

    // Act
    tokenBlacklistService.blacklistToken(emptyToken);

    // Assert
    assertTrue(tokenBlacklistService.isBlacklisted(emptyToken));
  }

  @Test
  @DisplayName("Is blacklisted - Null token")
  void testIsBlacklisted_NullToken() {
    // Act & Assert - Should handle null gracefully or throw exception
    assertThrows(NullPointerException.class, () -> {
      tokenBlacklistService.isBlacklisted(null);
    });
  }

  @Test
  @DisplayName("Cleanup blacklist - Remove expired tokens")
  void testCleanupBlacklist_RemoveExpiredTokens() {
    // Arrange - Manually add tokens with different expiry times
    ConcurrentHashMap<String, Instant> blacklistedTokens = new ConcurrentHashMap<>();

    // Add an expired token (1 hour ago)
    String expiredToken = "expired.token";
    blacklistedTokens.put(expiredToken, Instant.now().minusSeconds(3600));

    // Add a valid token (1 hour from now)
    String validToken = "valid.token";
    blacklistedTokens.put(validToken, Instant.now().plusSeconds(3600));

    ReflectionTestUtils.setField(tokenBlacklistService, "blacklistedTokens", blacklistedTokens);

    // Act
    tokenBlacklistService.cleanupBlacklist();

    // Assert
    assertFalse(tokenBlacklistService.isBlacklisted(expiredToken));
    assertTrue(tokenBlacklistService.isBlacklisted(validToken));

    // Verify the internal map size
    assertEquals(1, blacklistedTokens.size());
    assertTrue(blacklistedTokens.containsKey(validToken));
    assertFalse(blacklistedTokens.containsKey(expiredToken));
  }

  @Test
  @DisplayName("Cleanup blacklist - No expired tokens")
  void testCleanupBlacklist_NoExpiredTokens() {
    // Arrange - Add only valid tokens
    tokenBlacklistService.blacklistToken(testToken);
    tokenBlacklistService.blacklistToken(anotherToken);

    // Act
    tokenBlacklistService.cleanupBlacklist();

    // Assert - Both tokens should still be blacklisted
    assertTrue(tokenBlacklistService.isBlacklisted(testToken));
    assertTrue(tokenBlacklistService.isBlacklisted(anotherToken));

    ConcurrentHashMap<String, Instant> blacklistedTokens = (ConcurrentHashMap<String, Instant>) ReflectionTestUtils
        .getField(tokenBlacklistService, "blacklistedTokens");
    assertEquals(2, blacklistedTokens.size());
  }

  @Test
  @DisplayName("Cleanup blacklist - Empty blacklist")
  void testCleanupBlacklist_EmptyBlacklist() {
    // Act
    assertDoesNotThrow(() -> {
      tokenBlacklistService.cleanupBlacklist();
    });

    // Assert
    ConcurrentHashMap<String, Instant> blacklistedTokens = (ConcurrentHashMap<String, Instant>) ReflectionTestUtils
        .getField(tokenBlacklistService, "blacklistedTokens");
    assertEquals(0, blacklistedTokens.size());
  }

  @Test
  @DisplayName("Cleanup blacklist - All tokens expired")
  void testCleanupBlacklist_AllTokensExpired() {
    // Arrange - Manually add expired tokens
    ConcurrentHashMap<String, Instant> blacklistedTokens = new ConcurrentHashMap<>();
    blacklistedTokens.put("expired1", Instant.now().minusSeconds(7200)); // 2 hours ago
    blacklistedTokens.put("expired2", Instant.now().minusSeconds(3600)); // 1 hour ago
    blacklistedTokens.put("expired3", Instant.now().minusSeconds(1800)); // 30 minutes ago

    ReflectionTestUtils.setField(tokenBlacklistService, "blacklistedTokens", blacklistedTokens);

    // Act
    tokenBlacklistService.cleanupBlacklist();

    // Assert - All tokens should be removed
    assertFalse(tokenBlacklistService.isBlacklisted("expired1"));
    assertFalse(tokenBlacklistService.isBlacklisted("expired2"));
    assertFalse(tokenBlacklistService.isBlacklisted("expired3"));

    assertEquals(0, blacklistedTokens.size());
  }

  @Test
  @DisplayName("Token expiry calculation - Correct expiry time")
  void testTokenExpiryCalculation() {
    // Arrange
    Instant beforeBlacklist = Instant.now();

    // Act
    tokenBlacklistService.blacklistToken(testToken);

    // Assert
    ConcurrentHashMap<String, Instant> blacklistedTokens = (ConcurrentHashMap<String, Instant>) ReflectionTestUtils
        .getField(tokenBlacklistService, "blacklistedTokens");

    Instant tokenExpiry = blacklistedTokens.get(testToken);
    assertNotNull(tokenExpiry);

    // The expiry should be approximately 1 hour from now (allowing 1 second
    // tolerance)
    Instant expectedExpiry = beforeBlacklist.plusSeconds(3600);
    assertTrue(tokenExpiry.isAfter(expectedExpiry.minusSeconds(1)));
    assertTrue(tokenExpiry.isBefore(expectedExpiry.plusSeconds(1)));
  }

  @Test
  @DisplayName("Concurrent access - Thread safety")
  void testConcurrentAccess_ThreadSafety() throws InterruptedException {
    // Arrange
    final int numberOfThreads = 10;
    final int tokensPerThread = 100;
    Thread[] threads = new Thread[numberOfThreads];

    // Act - Create multiple threads that blacklist tokens simultaneously
    for (int i = 0; i < numberOfThreads; i++) {
      final int threadId = i;
      threads[i] = new Thread(() -> {
        for (int j = 0; j < tokensPerThread; j++) {
          String token = "thread" + threadId + ".token" + j;
          tokenBlacklistService.blacklistToken(token);
        }
      });
      threads[i].start();
    }

    // Wait for all threads to complete
    for (Thread thread : threads) {
      thread.join();
    }

    // Assert - All tokens should be blacklisted
    ConcurrentHashMap<String, Instant> blacklistedTokens = (ConcurrentHashMap<String, Instant>) ReflectionTestUtils
        .getField(tokenBlacklistService, "blacklistedTokens");

    assertEquals(numberOfThreads * tokensPerThread, blacklistedTokens.size());

    // Verify random tokens are blacklisted
    assertTrue(tokenBlacklistService.isBlacklisted("thread0.token0"));
    assertTrue(tokenBlacklistService.isBlacklisted("thread5.token50"));
    assertTrue(tokenBlacklistService.isBlacklisted("thread9.token99"));
  }
}
