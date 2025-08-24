package vn.edu.fpt.common.cache;

import java.util.concurrent.Callable;

import org.springframework.cache.Cache;
import org.springframework.cache.support.AbstractValueAdaptingCache;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import lombok.extern.slf4j.Slf4j;

/**
 * Resilient Cache implementation that falls back to direct data access when
 * Redis is unavailable
 * This cache wrapper provides seamless fallback behavior for Spring Cache
 * annotations
 */
@Slf4j
public class ResilientCache extends AbstractValueAdaptingCache {

    private final String name;
    private final CacheService cacheService;

    public ResilientCache(String name, CacheService cacheService) {
        super(true); // Allow null values
        this.name = name;
        this.cacheService = cacheService;
    }

    @Override
    @NonNull
    public String getName() {
        return name;
    }

    @Override
    @NonNull
    public Object getNativeCache() {
        return cacheService;
    }

    @Override
    protected Object lookup(@NonNull Object key) {
        String cacheKey = generateKey(key);

        if (!cacheService.isRedisAvailable()) {
            log.debug("Redis unavailable, cache lookup skipped for key: {}", cacheKey);
            return null; // This will trigger the fallback mechanism in Spring Cache
        }

        try {
            return cacheService.exists(cacheKey) ? cacheService.getOrFallback(cacheKey, () -> null, Object.class)
                    : null;
        } catch (Exception e) {
            log.warn("Cache lookup failed for key: {}, error: {}", cacheKey, e.getMessage());
            return null;
        }
    }

    @Override
    public void put(@NonNull Object key, @Nullable Object value) {
        String cacheKey = generateKey(key);

        if (value == null) {
            log.debug("Skipping cache put for null value, key: {}", cacheKey);
            return;
        }

        try {
            cacheService.put(cacheKey, value);
            log.debug("Successfully cached value for key: {}", cacheKey);
        } catch (Exception e) {
            log.warn("Failed to cache value for key: {}, error: {}", cacheKey, e.getMessage());
            // Don't throw exception, just log it - cache failures shouldn't break the
            // application
        }
    }

    @Override
    public Cache.ValueWrapper putIfAbsent(@NonNull Object key, @Nullable Object value) {
        String cacheKey = generateKey(key);

        // Check if key already exists
        if (cacheService.exists(cacheKey)) {
            return get(key);
        }

        // Put the value and return null (indicating the put was successful)
        put(key, value);
        return null;
    }

    @Override
    public void evict(@NonNull Object key) {
        String cacheKey = generateKey(key);

        try {
            cacheService.evict(cacheKey);
            log.debug("Successfully evicted key: {}", cacheKey);
        } catch (Exception e) {
            log.warn("Failed to evict key: {}, error: {}", cacheKey, e.getMessage());
            // Don't throw exception, just log it
        }
    }

    @Override
    public void clear() {
        log.warn("Clear operation not supported for resilient cache: {}", name);
        // Note: We don't implement clear() because it would require pattern matching
        // which is expensive and not always reliable across different Redis versions
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T get(@NonNull Object key, @NonNull Callable<T> valueLoader) {
        String cacheKey = generateKey(key);

        // If Redis is not available, directly call the value loader
        if (!cacheService.isRedisAvailable()) {
            log.debug("Redis unavailable, directly calling value loader for key: {}", cacheKey);
            try {
                return valueLoader.call();
            } catch (Exception e) {
                throw new Cache.ValueRetrievalException(key, valueLoader, e);
            }
        }

        // Use the cache service with fallback
        try {
            return cacheService.getOrFallback(cacheKey, () -> {
                try {
                    return valueLoader.call();
                } catch (Exception e) {
                    throw new RuntimeException("Failed to load value", e);
                }
            }, (Class<T>) Object.class);
        } catch (RuntimeException e) {
            if (e.getCause() instanceof Exception) {
                throw new Cache.ValueRetrievalException(key, valueLoader, e.getCause());
            }
            throw e;
        }
    }

    /**
     * Generate cache key from the given key object
     * 
     * @param key The key object
     * @return String representation of the key
     */
    private String generateKey(Object key) {
        if (key == null) {
            return "null";
        }

        return name + ":" + key.toString();
    }

    /**
     * Check if Redis is currently available
     * 
     * @return true if Redis is available, false otherwise
     */
    public boolean isRedisAvailable() {
        return cacheService.isRedisAvailable();
    }
}
