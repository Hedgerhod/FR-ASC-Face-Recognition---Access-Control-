package com.fracs.access_management_service.configs;

import com.fracs.access_management_service.services.PresignedUrlCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class CacheCleanupConfig {

    @Autowired
    private PresignedUrlCacheService presignedUrlCacheService;

    /**
     * Clean up expired presigned URL cache entries every hour
     */
    @Scheduled(fixedRate = 3600000) // 1 hour in milliseconds
    public void cleanupExpiredCacheEntries() {
        try {
            int removedCount = presignedUrlCacheService.cleanupExpiredEntries();
            if (removedCount > 0) {
                System.out.println("[INFO] Cache cleanup: Removed " + removedCount + " expired entries");
            }
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to cleanup expired cache entries: " + e.getMessage());
        }
    }

    /**
     * Log cache statistics every 6 hours
     */
    @Scheduled(fixedRate = 21600000) // 6 hours in milliseconds
    public void logCacheStatistics() {
        try {
            PresignedUrlCacheService.CacheStatistics stats = presignedUrlCacheService.getCacheStatistics();
            System.out.println("[INFO] Cache statistics - Total: " + stats.getTotalEntries() + 
                             ", Valid: " + stats.getValidEntries() + 
                             ", Expired: " + stats.getExpiredEntries());
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to log cache statistics: " + e.getMessage());
        }
    }
} 