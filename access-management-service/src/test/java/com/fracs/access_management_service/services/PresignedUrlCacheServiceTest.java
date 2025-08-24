package com.fracs.access_management_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.fracs.access_management_service.helper.aws.AwsS3Helper;
import com.fracs.access_management_service.services.PresignedUrlCacheService.CacheStatistics;

/**
 * Unit tests for PresignedUrlCacheService
 */
@ExtendWith(MockitoExtension.class)
class PresignedUrlCacheServiceTest {

  @Mock
  private AwsS3Helper awsS3Helper;

  @InjectMocks
  private PresignedUrlCacheService presignedUrlCacheService;

  private static final String TEST_S3_KEY = "test/image.jpg";
  private static final String TEST_PRESIGNED_URL = "https://s3.amazonaws.com/bucket/test/image.jpg?X-Amz-Algorithm=...";

  @BeforeEach
  void setUp() {
    // Set test configuration values
    ReflectionTestUtils.setField(presignedUrlCacheService, "cacheDurationSeconds", 3600);
    ReflectionTestUtils.setField(presignedUrlCacheService, "bufferSeconds", 5);

    // Clear cache before each test
    presignedUrlCacheService.clearCache();
  }

  @Test
  void getCachedPresignedUrl_ShouldReturnNull_WhenS3KeyIsNull() {
    // Act
    String result = presignedUrlCacheService.getCachedPresignedUrl(null);

    // Assert
    assertNull(result);
    verifyNoInteractions(awsS3Helper);
  }

  @Test
  void getCachedPresignedUrl_ShouldReturnNull_WhenS3KeyIsEmpty() {
    // Act
    String result = presignedUrlCacheService.getCachedPresignedUrl("");

    // Assert
    assertNull(result);
    verifyNoInteractions(awsS3Helper);
  }

  @Test
  void getCachedPresignedUrl_ShouldReturnNull_WhenS3KeyIsBlank() {
    // Act
    String result = presignedUrlCacheService.getCachedPresignedUrl("   ");

    // Assert
    assertNull(result);
    verifyNoInteractions(awsS3Helper);
  }

  @Test
  void getCachedPresignedUrl_ShouldGenerateNewUrl_WhenNotInCache() {
    // Arrange
    when(awsS3Helper.generatePresignedUrl(TEST_S3_KEY)).thenReturn(TEST_PRESIGNED_URL);

    // Act
    String result = presignedUrlCacheService.getCachedPresignedUrl(TEST_S3_KEY);

    // Assert
    assertEquals(TEST_PRESIGNED_URL, result);
    verify(awsS3Helper).generatePresignedUrl(TEST_S3_KEY);
  }

  @Test
  void getCachedPresignedUrl_ShouldReturnCachedUrl_WhenInCacheAndNotExpired() {
    // Arrange
    when(awsS3Helper.generatePresignedUrl(TEST_S3_KEY)).thenReturn(TEST_PRESIGNED_URL);

    // First call - should generate and cache
    String firstResult = presignedUrlCacheService.getCachedPresignedUrl(TEST_S3_KEY);

    // Act - Second call should return cached value
    String secondResult = presignedUrlCacheService.getCachedPresignedUrl(TEST_S3_KEY);

    // Assert
    assertEquals(TEST_PRESIGNED_URL, firstResult);
    assertEquals(TEST_PRESIGNED_URL, secondResult);
    assertEquals(firstResult, secondResult);

    // Should only call AWS S3 helper once
    verify(awsS3Helper, times(1)).generatePresignedUrl(TEST_S3_KEY);
  }

  @Test
  void getCachedPresignedUrl_ShouldReturnNull_WhenAwsS3HelperReturnsNull() {
    // Arrange
    when(awsS3Helper.generatePresignedUrl(TEST_S3_KEY)).thenReturn(null);

    // Act
    String result = presignedUrlCacheService.getCachedPresignedUrl(TEST_S3_KEY);

    // Assert
    assertNull(result);
    verify(awsS3Helper).generatePresignedUrl(TEST_S3_KEY);
  }

  @Test
  void getCachedPresignedUrl_ShouldReturnNull_WhenAwsS3HelperReturnsEmptyString() {
    // Arrange
    when(awsS3Helper.generatePresignedUrl(TEST_S3_KEY)).thenReturn("");

    // Act
    String result = presignedUrlCacheService.getCachedPresignedUrl(TEST_S3_KEY);

    // Assert
    assertNull(result);
    verify(awsS3Helper).generatePresignedUrl(TEST_S3_KEY);
  }

  @Test
  void getCachedPresignedUrl_ShouldReturnNull_WhenAwsS3HelperThrowsException() {
    // Arrange
    when(awsS3Helper.generatePresignedUrl(TEST_S3_KEY))
        .thenThrow(new RuntimeException("AWS S3 error"));

    // Act
    String result = presignedUrlCacheService.getCachedPresignedUrl(TEST_S3_KEY);

    // Assert
    assertNull(result);
    verify(awsS3Helper).generatePresignedUrl(TEST_S3_KEY);
  }

  @Test
  void getCachedPresignedUrl_ShouldGenerateNewUrl_WhenCachedEntryIsExpired() throws InterruptedException {
    // Arrange - Set very short cache duration
    ReflectionTestUtils.setField(presignedUrlCacheService, "cacheDurationSeconds", 1);
    ReflectionTestUtils.setField(presignedUrlCacheService, "bufferSeconds", 0);

    when(awsS3Helper.generatePresignedUrl(TEST_S3_KEY))
        .thenReturn(TEST_PRESIGNED_URL)
        .thenReturn(TEST_PRESIGNED_URL + "_new");

    // First call - should generate and cache
    String firstResult = presignedUrlCacheService.getCachedPresignedUrl(TEST_S3_KEY);

    // Wait for cache to expire
    Thread.sleep(1100);

    // Act - Second call should generate new URL due to expiration
    String secondResult = presignedUrlCacheService.getCachedPresignedUrl(TEST_S3_KEY);

    // Assert
    assertEquals(TEST_PRESIGNED_URL, firstResult);
    assertEquals(TEST_PRESIGNED_URL + "_new", secondResult);

    // Should call AWS S3 helper twice
    verify(awsS3Helper, times(2)).generatePresignedUrl(TEST_S3_KEY);
  }

  @Test
  void removeFromCache_ShouldRemoveEntry() {
    // Arrange
    when(awsS3Helper.generatePresignedUrl(TEST_S3_KEY)).thenReturn(TEST_PRESIGNED_URL);

    // Cache a URL
    presignedUrlCacheService.getCachedPresignedUrl(TEST_S3_KEY);

    // Act
    presignedUrlCacheService.removeFromCache(TEST_S3_KEY);

    // Second call should generate new URL (not from cache)
    presignedUrlCacheService.getCachedPresignedUrl(TEST_S3_KEY);

    // Assert
    verify(awsS3Helper, times(2)).generatePresignedUrl(TEST_S3_KEY);
  }

  @Test
  void removeFromCache_ShouldHandleNullKey() {
    // Act & Assert - Should not throw exception
    assertDoesNotThrow(() -> presignedUrlCacheService.removeFromCache(null));
  }

  @Test
  void clearCache_ShouldRemoveAllEntries() {
    // Arrange
    when(awsS3Helper.generatePresignedUrl(anyString())).thenReturn(TEST_PRESIGNED_URL);

    // Cache multiple URLs
    presignedUrlCacheService.getCachedPresignedUrl("key1");
    presignedUrlCacheService.getCachedPresignedUrl("key2");
    presignedUrlCacheService.getCachedPresignedUrl("key3");

    // Act
    presignedUrlCacheService.clearCache();

    // Check cache is empty
    CacheStatistics stats = presignedUrlCacheService.getCacheStatistics();

    // Assert
    assertEquals(0, stats.getTotalEntries());
    verify(awsS3Helper, times(3)).generatePresignedUrl(anyString());
  }

  @Test
  void getCacheStatistics_ShouldReturnCorrectStatistics() {
    // Arrange
    when(awsS3Helper.generatePresignedUrl(anyString())).thenReturn(TEST_PRESIGNED_URL);

    // Cache some URLs
    presignedUrlCacheService.getCachedPresignedUrl("key1");
    presignedUrlCacheService.getCachedPresignedUrl("key2");

    // Act
    CacheStatistics stats = presignedUrlCacheService.getCacheStatistics();

    // Assert
    assertEquals(2, stats.getTotalEntries());
    assertEquals(2, stats.getValidEntries());
    assertEquals(0, stats.getExpiredEntries());
    assertEquals(3600, stats.getCacheDurationSeconds());
    assertEquals(5, stats.getBufferSeconds());
  }

  @Test
  void getCacheStatistics_ShouldCountExpiredEntries() throws InterruptedException {
    // Arrange - Set very short cache duration
    ReflectionTestUtils.setField(presignedUrlCacheService, "cacheDurationSeconds", 0);
    ReflectionTestUtils.setField(presignedUrlCacheService, "bufferSeconds", 0);

    when(awsS3Helper.generatePresignedUrl(anyString())).thenReturn(TEST_PRESIGNED_URL);

    // Cache URLs (they will be immediately expired due to duration = 0)
    presignedUrlCacheService.getCachedPresignedUrl("key1");
    presignedUrlCacheService.getCachedPresignedUrl("key2");

    // Wait a tiny bit to ensure expiration
    Thread.sleep(1);

    // Act
    CacheStatistics stats = presignedUrlCacheService.getCacheStatistics();

    // Assert
    assertEquals(2, stats.getTotalEntries());
    assertEquals(0, stats.getValidEntries());
    assertEquals(2, stats.getExpiredEntries());
  }

  @Test
  void cleanupExpiredEntries_ShouldRemoveExpiredEntries() throws InterruptedException {
    // Arrange - Set very short cache duration
    ReflectionTestUtils.setField(presignedUrlCacheService, "cacheDurationSeconds", 0);
    ReflectionTestUtils.setField(presignedUrlCacheService, "bufferSeconds", 0);

    when(awsS3Helper.generatePresignedUrl(anyString())).thenReturn(TEST_PRESIGNED_URL);

    // Cache URLs (they will be immediately expired)
    presignedUrlCacheService.getCachedPresignedUrl("key1");
    presignedUrlCacheService.getCachedPresignedUrl("key2");
    presignedUrlCacheService.getCachedPresignedUrl("key3");

    // Wait a tiny bit to ensure expiration
    Thread.sleep(1);

    // Act
    int removedCount = presignedUrlCacheService.cleanupExpiredEntries();

    // Assert
    assertEquals(3, removedCount);

    CacheStatistics stats = presignedUrlCacheService.getCacheStatistics();
    assertEquals(0, stats.getTotalEntries());
  }

  @Test
  void cleanupExpiredEntries_ShouldReturnZero_WhenNoExpiredEntries() {
    // Arrange
    when(awsS3Helper.generatePresignedUrl(anyString())).thenReturn(TEST_PRESIGNED_URL);

    // Cache URLs with normal duration
    presignedUrlCacheService.getCachedPresignedUrl("key1");
    presignedUrlCacheService.getCachedPresignedUrl("key2");

    // Act
    int removedCount = presignedUrlCacheService.cleanupExpiredEntries();

    // Assert
    assertEquals(0, removedCount);

    CacheStatistics stats = presignedUrlCacheService.getCacheStatistics();
    assertEquals(2, stats.getTotalEntries());
  }

  @Test
  void getCachedPresignedUrl_ShouldHandleMultipleS3Keys() {
    // Arrange
    String key1 = "folder1/image1.jpg";
    String key2 = "folder2/image2.jpg";
    String url1 = "https://s3.amazonaws.com/bucket/folder1/image1.jpg?...";
    String url2 = "https://s3.amazonaws.com/bucket/folder2/image2.jpg?...";

    when(awsS3Helper.generatePresignedUrl(key1)).thenReturn(url1);
    when(awsS3Helper.generatePresignedUrl(key2)).thenReturn(url2);

    // Act
    String result1 = presignedUrlCacheService.getCachedPresignedUrl(key1);
    String result2 = presignedUrlCacheService.getCachedPresignedUrl(key2);

    // Get same keys again - should return cached values
    String result1Cached = presignedUrlCacheService.getCachedPresignedUrl(key1);
    String result2Cached = presignedUrlCacheService.getCachedPresignedUrl(key2);

    // Assert
    assertEquals(url1, result1);
    assertEquals(url2, result2);
    assertEquals(result1, result1Cached);
    assertEquals(result2, result2Cached);

    verify(awsS3Helper, times(1)).generatePresignedUrl(key1);
    verify(awsS3Helper, times(1)).generatePresignedUrl(key2);

    CacheStatistics stats = presignedUrlCacheService.getCacheStatistics();
    assertEquals(2, stats.getTotalEntries());
  }

  @Test
  void cacheStatistics_ShouldHaveCorrectGetters() {
    // Act
    CacheStatistics stats = new CacheStatistics(10, 8, 2, 3600, 5);

    // Assert
    assertEquals(10, stats.getTotalEntries());
    assertEquals(8, stats.getValidEntries());
    assertEquals(2, stats.getExpiredEntries());
    assertEquals(3600, stats.getCacheDurationSeconds());
    assertEquals(5, stats.getBufferSeconds());
  }
}
