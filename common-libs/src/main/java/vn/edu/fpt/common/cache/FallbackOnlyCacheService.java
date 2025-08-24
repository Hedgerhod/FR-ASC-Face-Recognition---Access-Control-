package vn.edu.fpt.common.cache;

import java.util.function.Supplier;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

/**
 * Fallback-only Cache Service that bypasses Redis entirely
 * This service is used when Redis is completely unavailable and we want to skip
 * caching
 */
@Service
@Slf4j
public class FallbackOnlyCacheService {

    public <T> T getOrFallback(String key, Supplier<T> fallbackSupplier, Class<T> clazz, long ttlSeconds) {
        log.debug("Redis unavailable, using fallback directly for key: {}", key);
        return fallbackSupplier.get();
    }

    public <T> T getOrFallback(String key, Supplier<T> fallbackSupplier, Class<T> clazz) {
        log.debug("Redis unavailable, using fallback directly for key: {}", key);
        return fallbackSupplier.get();
    }

    public void put(String key, Object value, long ttlSeconds) {
        log.debug("Redis unavailable, skipping cache put for key: {}", key);
        // Do nothing - no caching available
    }

    public void put(String key, Object value) {
        log.debug("Redis unavailable, skipping cache put for key: {}", key);
        // Do nothing - no caching available
    }

    public void evict(String key) {
        log.debug("Redis unavailable, skipping cache evict for key: {}", key);
        // Do nothing - no caching available
    }

    public void evictAll(String... keys) {
        log.debug("Redis unavailable, skipping cache evict for keys: {}", (Object) keys);
        // Do nothing - no caching available
    }

    public boolean exists(String key) {
        return false; // Never exists when Redis is unavailable
    }

    public boolean isRedisAvailable() {
        return false; // Always report Redis as unavailable
    }
}
