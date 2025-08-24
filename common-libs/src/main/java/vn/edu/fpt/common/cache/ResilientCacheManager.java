package vn.edu.fpt.common.cache;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.lang.NonNull;

import lombok.extern.slf4j.Slf4j;

/**
 * Resilient Cache Manager that creates ResilientCache instances
 * This cache manager provides automatic fallback to database when Redis is
 * unavailable
 */
@Slf4j
public class ResilientCacheManager implements CacheManager {

    private final CacheService cacheService;
    private final ConcurrentMap<String, Cache> cacheMap = new ConcurrentHashMap<>();

    public ResilientCacheManager(CacheService cacheService) {
        this.cacheService = cacheService;
    }

    @Override
    public Cache getCache(@NonNull String name) {
        return cacheMap.computeIfAbsent(name, cacheName -> {
            log.debug("Creating new resilient cache: {}", cacheName);
            return new ResilientCache(cacheName, cacheService);
        });
    }

    @Override
    @NonNull
    public Collection<String> getCacheNames() {
        return cacheMap.keySet();
    }

    /**
     * Check if Redis is available for all caches
     * 
     * @return true if Redis is available, false otherwise
     */
    public boolean isRedisAvailable() {
        return cacheService.isRedisAvailable();
    }

    /**
     * Get cache service instance
     * 
     * @return the cache service
     */
    public CacheService getCacheService() {
        return cacheService;
    }

    /**
     * Clear all caches (only removes from local cache map, does not clear Redis)
     */
    public void clearAll() {
        log.info("Clearing all cache instances from cache manager");
        cacheMap.clear();
    }
}
