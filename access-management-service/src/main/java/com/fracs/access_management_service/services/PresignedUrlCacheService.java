package com.fracs.access_management_service.services;

import com.fracs.access_management_service.helper.aws.AwsS3Helper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class PresignedUrlCacheService {

    @Autowired
    private AwsS3Helper awsS3Helper;

    @Value("${app.cache.presigned-url.duration-seconds:3600}")
    private int cacheDurationSeconds;

    @Value("${app.cache.presigned-url.buffer-seconds:5}")
    private int bufferSeconds;

    private static class PresignedUrlCacheEntry {
        private final String url;
        private final long expiresAtMillis;

        PresignedUrlCacheEntry(String url, long expiresAtMillis) {
            this.url = url;
            this.expiresAtMillis = expiresAtMillis;
        }

        public String getUrl() {
            return url;
        }

        public long getExpiresAtMillis() {
            return expiresAtMillis;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expiresAtMillis;
        }
    }

    private final ConcurrentHashMap<String, PresignedUrlCacheEntry> cache = new ConcurrentHashMap<>();

    /**
     * Get cached presigned URL or generate new one if expired/not exists
     * 
     * @param s3Key the S3 key for the file
     * @return presigned URL
     */
    public String getCachedPresignedUrl(String s3Key) {
        if (s3Key == null || s3Key.trim().isEmpty()) {
            return null;
        }

        // Check cache first
        PresignedUrlCacheEntry entry = cache.get(s3Key);
        if (entry != null && !entry.isExpired()) {
            return entry.getUrl();
        }

        // Generate new presigned URL
        try {
            String url = awsS3Helper.generatePresignedUrl(s3Key);
            if (url != null && !url.trim().isEmpty()) {
                long now = System.currentTimeMillis();
                long expiresAt = now + TimeUnit.SECONDS.toMillis(cacheDurationSeconds - bufferSeconds);
                
                PresignedUrlCacheEntry newEntry = new PresignedUrlCacheEntry(url, expiresAt);
                cache.put(s3Key, newEntry);
                
                return url;
            } else {
                System.err.println("[ERROR] Failed to generate presigned URL for S3 key: " + s3Key);
                return null;
            }
        } catch (Exception e) {
            System.err.println("[ERROR] Exception generating presigned URL for S3 key: " + s3Key + " - " + e.getMessage());
            return null;
        }
    }

    /**
     * Remove cached entry for a specific S3 key
     * 
     * @param s3Key the S3 key to remove from cache
     */
    public void removeFromCache(String s3Key) {
        if (s3Key != null) {
            cache.remove(s3Key);
        }
    }

    /**
     * Clear all cached entries
     */
    public void clearCache() {
        cache.clear();
    }

    /**
     * Get cache statistics
     * 
     * @return cache statistics
     */
    public CacheStatistics getCacheStatistics() {
        long now = System.currentTimeMillis();
        long validEntries = cache.values().stream()
                .filter(entry -> !entry.isExpired())
                .count();
        
        long expiredEntries = cache.values().stream()
                .filter(PresignedUrlCacheEntry::isExpired)
                .count();

        return new CacheStatistics(
                cache.size(),
                validEntries,
                expiredEntries,
                cacheDurationSeconds,
                bufferSeconds
        );
    }

    /**
     * Clean up expired entries from cache
     * 
     * @return number of entries removed
     */
    public int cleanupExpiredEntries() {
        int removedCount = 0;
        long now = System.currentTimeMillis();
        
        for (var entry : cache.entrySet()) {
            if (entry.getValue().isExpired()) {
                cache.remove(entry.getKey());
                removedCount++;
            }
        }
        
        return removedCount;
    }

    /**
     * Cache statistics
     */
    public static class CacheStatistics {
        private final int totalEntries;
        private final long validEntries;
        private final long expiredEntries;
        private final int cacheDurationSeconds;
        private final int bufferSeconds;

        public CacheStatistics(int totalEntries, long validEntries, long expiredEntries, 
                             int cacheDurationSeconds, int bufferSeconds) {
            this.totalEntries = totalEntries;
            this.validEntries = validEntries;
            this.expiredEntries = expiredEntries;
            this.cacheDurationSeconds = cacheDurationSeconds;
            this.bufferSeconds = bufferSeconds;
        }

        public int getTotalEntries() { return totalEntries; }
        public long getValidEntries() { return validEntries; }
        public long getExpiredEntries() { return expiredEntries; }
        public int getCacheDurationSeconds() { return cacheDurationSeconds; }
        public int getBufferSeconds() { return bufferSeconds; }
    }
} 