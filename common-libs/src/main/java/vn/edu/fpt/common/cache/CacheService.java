package vn.edu.fpt.common.cache;

import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import lombok.extern.slf4j.Slf4j;

/**
 * Universal Cache Service with Redis fallback mechanism
 * When Redis is unavailable, automatically falls back to direct database
 * operations
 */
@Service
@Slf4j
public class CacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final RedisHealthChecker redisHealthChecker;
    private static final ObjectMapper objectMapper;

    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.findAndRegisterModules();
    }

    public CacheService(@Qualifier("cacheRedisTemplate") RedisTemplate<String, Object> redisTemplate,
            RedisHealthChecker redisHealthChecker) {
        this.redisTemplate = redisTemplate;
        this.redisHealthChecker = redisHealthChecker;

        // Log warning if Redis components are null (fallback-only mode)
        if (redisTemplate == null || redisHealthChecker == null) {
            log.warn("CacheService initialized in fallback-only mode (Redis unavailable)");
        }
    }

    /**
     * Get data from cache with fallback to database
     * 
     * @param key              The cache key
     * @param fallbackSupplier The supplier to get data from database when cache is
     *                         unavailable
     * @param clazz            The class type of the cached data
     * @param ttlSeconds       Time to live in seconds (only used when Redis is
     *                         available)
     * @return The cached data or data from fallback supplier
     */
    @SuppressWarnings("unchecked")
    public <T> T getOrFallback(String key, Supplier<T> fallbackSupplier, Class<T> clazz, long ttlSeconds) {
        // Check if Redis components are available
        if (redisTemplate == null || redisHealthChecker == null || !redisHealthChecker.isRedisAvailable()) {
            log.debug("Redis is not available, using fallback for key: {}", key);
            return fallbackSupplier.get();
        }

        try {
            // Try to get from Redis cache
            Object cachedValue = redisTemplate.opsForValue().get(key);

            if (cachedValue != null) {
                log.debug("Cache hit for key: {}", key);

                // Handle type conversion for cached values
                if (clazz.isInstance(cachedValue)) {
                    // Direct cast if the object is already of the correct type
                    return (T) cachedValue;
                } else {
                    // Special handling for Optional types
                    if (clazz == Optional.class) {
                        return handleOptionalConversion(cachedValue);
                    }

                    // Convert from LinkedHashMap or other generic types to the target class
                    try {
                        return objectMapper.convertValue(cachedValue, clazz);
                    } catch (Exception conversionEx) {
                        log.warn(
                                "Failed to convert cached value for key: {} to type: {}. Error: {}. Falling back to database.",
                                key, clazz.getSimpleName(), conversionEx.getMessage());
                        // If conversion fails, evict the corrupted cache entry and fall back to
                        // database
                        redisTemplate.delete(key);
                        return fallbackSupplier.get();
                    }
                }
            }

            log.debug("Cache miss for key: {}, fetching from database", key);
            // Cache miss, get from database and cache it
            T value = fallbackSupplier.get();

            if (value != null) {
                // Cache the value for future requests
                redisTemplate.opsForValue().set(key, value, ttlSeconds, TimeUnit.SECONDS);
                log.debug("Cached value for key: {} with TTL: {} seconds", key, ttlSeconds);
            }

            return value;

        } catch (Exception e) {
            log.warn("Redis operation failed for key: {}, falling back to database. Error: {}",
                    key, e.getMessage());
            // Mark Redis as potentially unavailable for health check
            if (redisHealthChecker != null) {
                redisHealthChecker.recordFailure();
            }
            return fallbackSupplier.get();
        }
    }

    /**
     * Get data from cache with fallback to database (with default 1 hour TTL)
     */
    public <T> T getOrFallback(String key, Supplier<T> fallbackSupplier, Class<T> clazz) {
        return getOrFallback(key, fallbackSupplier, clazz, 3600); // 1 hour default
    }

    /**
     * Get data from cache with fallback to database using TypeReference for complex
     * generic types
     * 
     * @param key              The cache key
     * @param fallbackSupplier The supplier to get data from database when cache is
     *                         unavailable
     * @param typeReference    The TypeReference for the target type
     * @param ttlSeconds       Time to live in seconds
     * @return The cached data or data from fallback supplier
     */
    public <T> T getOrFallback(String key, Supplier<T> fallbackSupplier, TypeReference<T> typeReference,
            long ttlSeconds) {
        // Check if Redis components are available
        if (redisTemplate == null || redisHealthChecker == null || !redisHealthChecker.isRedisAvailable()) {
            log.debug("Redis is not available, using fallback for key: {}", key);
            return fallbackSupplier.get();
        }

        try {
            // Try to get from Redis cache
            Object cachedValue = redisTemplate.opsForValue().get(key);

            if (cachedValue != null) {
                log.debug("Cache hit for key: {}", key);

                try {
                    // Use TypeReference for conversion to handle generic types properly
                    return objectMapper.convertValue(cachedValue, typeReference);
                } catch (Exception conversionEx) {
                    log.warn(
                            "Failed to convert cached value for key: {} to type: {}. Error: {}. Falling back to database.",
                            key, typeReference.getType(), conversionEx.getMessage());
                    // If conversion fails, evict the corrupted cache entry and fall back to
                    // database
                    redisTemplate.delete(key);
                    return fallbackSupplier.get();
                }
            }

            log.debug("Cache miss for key: {}, fetching from database", key);
            // Cache miss, get from database and cache it
            T value = fallbackSupplier.get();

            if (value != null) {
                // Cache the value for future requests
                redisTemplate.opsForValue().set(key, value, ttlSeconds, TimeUnit.SECONDS);
                log.debug("Cached value for key: {} with TTL: {} seconds", key, ttlSeconds);
            }

            return value;

        } catch (Exception e) {
            log.warn("Redis operation failed for key: {}, falling back to database. Error: {}",
                    key, e.getMessage());
            // Mark Redis as potentially unavailable for health check
            if (redisHealthChecker != null) {
                redisHealthChecker.recordFailure();
            }
            return fallbackSupplier.get();
        }
    }

    /**
     * Get data from cache with fallback to database using TypeReference (with
     * default 1 hour TTL)
     */
    public <T> T getOrFallback(String key, Supplier<T> fallbackSupplier, TypeReference<T> typeReference) {
        return getOrFallback(key, fallbackSupplier, typeReference, 3600); // 1 hour default
    }

    /**
     * Put data into cache (only if Redis is available)
     * 
     * @param key        The cache key
     * @param value      The value to cache
     * @param ttlSeconds Time to live in seconds
     */
    public void put(String key, Object value, long ttlSeconds) {
        if (redisTemplate == null || redisHealthChecker == null || !redisHealthChecker.isRedisAvailable()) {
            log.debug("Redis is not available, skipping cache put for key: {}", key);
            return;
        }

        try {
            redisTemplate.opsForValue().set(key, value, ttlSeconds, TimeUnit.SECONDS);
            log.debug("Successfully cached value for key: {} with TTL: {} seconds", key, ttlSeconds);
        } catch (Exception e) {
            log.warn("Failed to cache value for key: {}. Error: {}", key, e.getMessage());
            if (redisHealthChecker != null) {
                redisHealthChecker.recordFailure();
            }
        }
    }

    /**
     * Put data into cache with default 1 hour TTL
     */
    public void put(String key, Object value) {
        put(key, value, 3600); // 1 hour default
    }

    /**
     * Evict data from cache (only if Redis is available)
     * 
     * @param key The cache key to evict
     */
    public void evict(String key) {
        if (redisTemplate == null || redisHealthChecker == null || !redisHealthChecker.isRedisAvailable()) {
            log.debug("Redis is not available, skipping cache evict for key: {}", key);
            return;
        }

        try {
            Boolean deleted = redisTemplate.delete(key);
            log.debug("Evicted cache key: {}, result: {}", key, deleted);
        } catch (Exception e) {
            log.warn("Failed to evict cache key: {}. Error: {}", key, e.getMessage());
            if (redisHealthChecker != null) {
                redisHealthChecker.recordFailure();
            }
        }
    }

    /**
     * Evict multiple keys from cache
     * 
     * @param keys The cache keys to evict
     */
    public void evictAll(String... keys) {
        if (redisTemplate == null || redisHealthChecker == null || !redisHealthChecker.isRedisAvailable()) {
            log.debug("Redis is not available, skipping cache evict for keys: {}", (Object) keys);
            return;
        }

        try {
            Long deletedCount = redisTemplate.delete(java.util.Arrays.asList(keys));
            log.debug("Evicted {} cache keys", deletedCount);
        } catch (Exception e) {
            log.warn("Failed to evict cache keys. Error: {}", e.getMessage());
            if (redisHealthChecker != null) {
                redisHealthChecker.recordFailure();
            }
        }
    }

    /**
     * Check if a key exists in cache
     * 
     * @param key The cache key
     * @return true if key exists and Redis is available, false otherwise
     */
    public boolean exists(String key) {
        if (redisTemplate == null || redisHealthChecker == null || !redisHealthChecker.isRedisAvailable()) {
            return false;
        }

        try {
            Boolean exists = redisTemplate.hasKey(key);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            log.warn("Failed to check key existence: {}. Error: {}", key, e.getMessage());
            if (redisHealthChecker != null) {
                redisHealthChecker.recordFailure();
            }
            return false;
        }
    }

    /**
     * Get Redis availability status
     * 
     * @return true if Redis is available, false otherwise
     */
    public boolean isRedisAvailable() {
        return redisHealthChecker != null && redisHealthChecker.isRedisAvailable();
    }

    /**
     * Handle conversion of cached values to Optional types
     * 
     * @param cachedValue The value retrieved from cache
     * @return The properly converted Optional
     */
    @SuppressWarnings("unchecked")
    private <T> T handleOptionalConversion(Object cachedValue) {
        try {
            // If the cached value is a Map (LinkedHashMap), it likely represents a
            // serialized object
            if (cachedValue instanceof java.util.Map) {
                java.util.Map<String, Object> map = (java.util.Map<String, Object>) cachedValue;

                // Check if this map represents an Optional
                if (map.containsKey("present") && map.containsKey("value")) {
                    boolean isPresent = (Boolean) map.get("present");
                    if (isPresent) {
                        Object value = map.get("value");
                        return (T) Optional.of(value);
                    } else {
                        return (T) Optional.empty();
                    }
                }

                // If it's just a regular map representing the wrapped object, wrap it in
                // Optional
                return (T) Optional.of(cachedValue);
            }

            // For other types, wrap them in Optional
            return (T) Optional.of(cachedValue);

        } catch (Exception e) {
            log.warn("Failed to convert cached value to Optional. Error: {}", e.getMessage());
            return (T) Optional.empty();
        }
    }
}
