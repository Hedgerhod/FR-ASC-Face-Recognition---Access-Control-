package com.fracs.package_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import com.fracs.package_service.model.tokens.CancellationTokenData;
import com.fracs.package_service.model.tokens.RenewalTokenData;
import com.fracs.package_service.model.tokens.UpgradeTokenData;

class TokenCacheServiceTest {

  @InjectMocks
  private TokenCacheService tokenCacheService;

  @Mock
  private RedisTemplate<String, UpgradeTokenData> upgradeTokenRedisTemplate;

  @Mock
  private RedisTemplate<String, RenewalTokenData> renewalTokenRedisTemplate;

  @Mock
  private RedisTemplate<String, CancellationTokenData> cancellationTokenRedisTemplate;

  @Mock
  private RedisTemplate<String, String> redisTemplate;

  @Mock
  private ApplicationContext applicationContext;

  @Mock
  private ValueOperations<String, UpgradeTokenData> upgradeValueOperations;

  @Mock
  private ValueOperations<String, RenewalTokenData> renewalValueOperations;

  @Mock
  private ValueOperations<String, CancellationTokenData> cancellationValueOperations;

  @Mock
  private ValueOperations<String, String> stringValueOperations;

  private UpgradeTokenData mockUpgradeTokenData;
  private RenewalTokenData mockRenewalTokenData;
  private CancellationTokenData mockCancellationTokenData;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    // Setup mock value operations
    when(upgradeTokenRedisTemplate.opsForValue()).thenReturn(upgradeValueOperations);
    when(renewalTokenRedisTemplate.opsForValue()).thenReturn(renewalValueOperations);
    when(cancellationTokenRedisTemplate.opsForValue()).thenReturn(cancellationValueOperations);
    when(redisTemplate.opsForValue()).thenReturn(stringValueOperations);

    // Setup mock token data - using constructors since no @Builder annotation
    mockUpgradeTokenData = new UpgradeTokenData();
    mockUpgradeTokenData.setCustomerPackageId(1);
    mockUpgradeTokenData.setNewPackageId(2);
    mockUpgradeTokenData.setUpgradeAmount(new java.math.BigDecimal("500000"));
    mockUpgradeTokenData.setDiscountAmount(new java.math.BigDecimal("50000"));
    mockUpgradeTokenData.setFinalAmount(new java.math.BigDecimal("450000"));
    mockUpgradeTokenData.setExpiresAt(System.currentTimeMillis() + 3600000); // 1 hour

    mockRenewalTokenData = new RenewalTokenData();
    mockRenewalTokenData.setCustomerPackageId(1);
    mockRenewalTokenData.setRenewalAmount(new java.math.BigDecimal("1000000"));
    mockRenewalTokenData.setDiscountAmount(new java.math.BigDecimal("100000"));
    mockRenewalTokenData.setFinalAmount(new java.math.BigDecimal("900000"));
    mockRenewalTokenData.setExpiresAt(System.currentTimeMillis() + 3600000);

    mockCancellationTokenData = new CancellationTokenData();
    mockCancellationTokenData.setCustomerPackageId(1);
    mockCancellationTokenData.setUserId("user123");
    mockCancellationTokenData.setValidityHours(1L);
    mockCancellationTokenData.setCreatedTime(System.currentTimeMillis());
  }

  @Test
  @DisplayName("Store upgrade token - Success")
  void testStoreUpgradeToken_Success() {
    // Arrange
    String token = "upgrade_token_123";

    // Act
    assertDoesNotThrow(() -> {
      tokenCacheService.storeUpgradeToken(token, mockUpgradeTokenData);
    });

    // Assert
    verify(upgradeValueOperations).set(
        eq("upgrade_token:" + token),
        eq(mockUpgradeTokenData),
        eq(3600L),
        eq(TimeUnit.SECONDS));
  }

  @Test
  @DisplayName("Store upgrade token - Redis exception")
  void testStoreUpgradeToken_RedisException() {
    // Arrange
    String token = "upgrade_token_123";
    doThrow(new RuntimeException("Redis connection failed"))
        .when(upgradeValueOperations).set(anyString(), any(UpgradeTokenData.class), anyLong(), any(TimeUnit.class));

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      tokenCacheService.storeUpgradeToken(token, mockUpgradeTokenData);
    });

    assertEquals("Failed to store upgrade token", exception.getMessage());
  }

  @Test
  @DisplayName("Get upgrade token - Success")
  void testGetUpgradeToken_Success() {
    // Arrange
    String token = "upgrade_token_123";
    when(upgradeValueOperations.get("upgrade_token:" + token))
        .thenReturn(mockUpgradeTokenData);

    // Act
    UpgradeTokenData result = tokenCacheService.getUpgradeToken(token);

    // Assert
    assertNotNull(result);
    assertEquals(mockUpgradeTokenData.getCustomerPackageId(), result.getCustomerPackageId());
    assertEquals(mockUpgradeTokenData.getNewPackageId(), result.getNewPackageId());
    assertEquals(mockUpgradeTokenData.getUpgradeAmount(), result.getUpgradeAmount());
    verify(upgradeValueOperations).get("upgrade_token:" + token);
  }

  @Test
  @DisplayName("Get upgrade token - Not found")
  void testGetUpgradeToken_NotFound() {
    // Arrange
    String token = "upgrade_token_123";
    when(upgradeValueOperations.get("upgrade_token:" + token))
        .thenReturn(null);

    // Act
    UpgradeTokenData result = tokenCacheService.getUpgradeToken(token);

    // Assert
    assertNull(result);
    verify(upgradeValueOperations).get("upgrade_token:" + token);
  }

  @Test
  @DisplayName("Get upgrade token - Serialization error and cleanup")
  void testGetUpgradeToken_SerializationError() {
    // Arrange
    String token = "upgrade_token_123";
    when(upgradeValueOperations.get("upgrade_token:" + token))
        .thenThrow(new RuntimeException("Unrecognized field: corrupted data"));

    // Act
    UpgradeTokenData result = tokenCacheService.getUpgradeToken(token);

    // Assert
    assertNull(result);
    verify(upgradeTokenRedisTemplate).delete("upgrade_token:" + token);
  }

  @Test
  @DisplayName("Remove upgrade token - Success")
  void testRemoveUpgradeToken_Success() {
    // Arrange
    String token = "upgrade_token_123";

    // Act
    assertDoesNotThrow(() -> {
      tokenCacheService.removeUpgradeToken(token);
    });

    // Assert
    verify(upgradeTokenRedisTemplate).delete("upgrade_token:" + token);
  }

  @Test
  @DisplayName("Store renewal token - Success")
  void testStoreRenewalToken_Success() {
    // Arrange
    String token = "renewal_token_123";

    // Act
    assertDoesNotThrow(() -> {
      tokenCacheService.storeRenewalToken(token, mockRenewalTokenData);
    });

    // Assert
    verify(renewalValueOperations).set(
        eq("renewal_token:" + token),
        eq(mockRenewalTokenData),
        eq(3600L),
        eq(TimeUnit.SECONDS));
  }

  @Test
  @DisplayName("Get renewal token - Success")
  void testGetRenewalToken_Success() {
    // Arrange
    String token = "renewal_token_123";
    when(renewalValueOperations.get("renewal_token:" + token))
        .thenReturn(mockRenewalTokenData);

    // Act
    RenewalTokenData result = tokenCacheService.getRenewalToken(token);

    // Assert
    assertNotNull(result);
    assertEquals(mockRenewalTokenData.getCustomerPackageId(), result.getCustomerPackageId());
    assertEquals(mockRenewalTokenData.getRenewalAmount(), result.getRenewalAmount());
    verify(renewalValueOperations).get("renewal_token:" + token);
  }

  @Test
  @DisplayName("Remove renewal token - Success")
  void testRemoveRenewalToken_Success() {
    // Arrange
    String token = "renewal_token_123";

    // Act
    assertDoesNotThrow(() -> {
      tokenCacheService.removeRenewalToken(token);
    });

    // Assert
    verify(renewalTokenRedisTemplate).delete("renewal_token:" + token);
  }

  @Test
  @DisplayName("Store cancellation token - Success")
  void testStoreCancellationToken_Success() {
    // Arrange
    String token = "cancellation_token_123";

    // Act
    assertDoesNotThrow(() -> {
      tokenCacheService.storeCancellationToken(token, mockCancellationTokenData);
    });

    // Assert
    verify(cancellationValueOperations).set(
        eq("cancellation_token:" + token),
        eq(mockCancellationTokenData),
        eq(3600L),
        eq(TimeUnit.SECONDS));
  }

  @Test
  @DisplayName("Get cancellation token - Success")
  void testGetCancellationToken_Success() {
    // Arrange
    String token = "cancellation_token_123";
    when(cancellationValueOperations.get("cancellation_token:" + token))
        .thenReturn(mockCancellationTokenData);

    // Act
    CancellationTokenData result = tokenCacheService.getCancellationToken(token);

    // Assert
    assertNotNull(result);
    assertEquals(mockCancellationTokenData.getCustomerPackageId(), result.getCustomerPackageId());
    assertEquals(mockCancellationTokenData.getUserId(), result.getUserId());
    verify(cancellationValueOperations).get("cancellation_token:" + token);
  }

  @Test
  @DisplayName("Remove cancellation token - Success")
  void testRemoveCancellationToken_Success() {
    // Arrange
    String token = "cancellation_token_123";

    // Act
    assertDoesNotThrow(() -> {
      tokenCacheService.removeCancellationToken(token);
    });

    // Assert
    verify(cancellationTokenRedisTemplate).delete("cancellation_token:" + token);
  }

  @Test
  void testStorePaymentIdMapping_Success() {
    String paymentId = "payment_123";
    String token = "token_123";
    String tokenType = "UPGRADE";

    tokenCacheService.storePaymentIdMapping(paymentId, token, tokenType);

    verify(stringValueOperations).set(
        eq("payment_id_mapping:" + paymentId),
        eq("UPGRADE:token_123"),
        eq(3600L),
        eq(TimeUnit.SECONDS));
  }

  @Test
  @DisplayName("Get token by payment ID - Success")
  void testGetTokenByPaymentId_Success() {
    // Arrange
    String paymentId = "payment_123";
    String expectedToken = "token_123";
    // The service stores the value as "tokenType:token" and returns just the token
    // part
    when(stringValueOperations.get("payment_id_mapping:" + paymentId))
        .thenReturn("UPGRADE:token_123");

    // Act
    String result = tokenCacheService.getTokenByPaymentId(paymentId);

    // Assert
    assertEquals(expectedToken, result);
    verify(stringValueOperations).get("payment_id_mapping:" + paymentId);
  }

  @Test
  @DisplayName("Get token by payment ID - Not found")
  void testGetTokenByPaymentId_NotFound() {
    // Arrange
    String paymentId = "payment_123";
    when(stringValueOperations.get("payment_id_mapping:" + paymentId))
        .thenReturn(null);

    // Act
    String result = tokenCacheService.getTokenByPaymentId(paymentId);

    // Assert
    assertNull(result);
    verify(stringValueOperations).get("payment_id_mapping:" + paymentId);
  }

  @Test
  @DisplayName("Remove payment ID mapping - Success")
  void testRemovePaymentIdMapping_Success() {
    // Arrange
    String paymentId = "payment_123";

    // Act
    assertDoesNotThrow(() -> {
      tokenCacheService.removePaymentIdMapping(paymentId);
    });

    // Assert
    verify(redisTemplate).delete("payment_id_mapping:" + paymentId);
  }

  @Test
  @DisplayName("Clear token by payment ID - Success")
  void testClearTokenByPaymentId_Success() {
    // Arrange
    String paymentId = "payment_123";
    String token = "token_123";
    // Mock the Redis get operation to return the token type and value format
    when(stringValueOperations.get("payment_id_mapping:" + paymentId))
        .thenReturn("upgrade:token_123");

    // Act
    assertDoesNotThrow(() -> {
      tokenCacheService.clearTokenByPaymentId(paymentId);
    });

    // Assert
    // Verify that both getTokenByPaymentId and getTokenTypeByPaymentId are called
    verify(stringValueOperations, times(2)).get("payment_id_mapping:" + paymentId);
    verify(upgradeTokenRedisTemplate).delete("upgrade_token:" + token);
    verify(redisTemplate).delete("payment_id_mapping:" + paymentId);
  }

  @Test
  @DisplayName("Manual cleanup expired tokens - Success")
  void testManualCleanupExpiredTokens_Success() {
    // Act
    assertDoesNotThrow(() -> {
      tokenCacheService.manualCleanupExpiredTokens();
    });

    // Note: This method involves complex Redis operations
    // that would require more sophisticated mocking
    // Basic non-throwing behavior is tested here
  }

  @Test
  @DisplayName("Get token statistics - Success")
  void testGetTokenStatistics_Success() {
    // Act
    String result = tokenCacheService.getTokenStatistics();

    // Assert
    assertNotNull(result);
    assertTrue(result.contains("Token Statistics"));
    // The actual format depends on the implementation details
  }
}
