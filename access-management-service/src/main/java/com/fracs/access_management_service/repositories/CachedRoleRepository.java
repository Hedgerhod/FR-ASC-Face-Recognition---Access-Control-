package com.fracs.access_management_service.repositories;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;

import com.fracs.access_management_service.clients.RoleClient;

import lombok.extern.slf4j.Slf4j;

/**
 * Cached wrapper for Role operations to provide caching at the repository layer
 * This ensures we cache raw data rather than service responses
 * Includes fallback mechanisms when cache fails or is stale
 */
@Repository
@Slf4j
public class CachedRoleRepository {

  @Autowired
  private RoleClient roleClient;

  @Autowired
  private CacheManager cacheManager;

  // ===== HELPER METHODS FOR CACHE MANAGEMENT =====

  /**
   * Manually check if cache contains valid data and fallback if needed
   */
  private Integer getCachedRoleIdByName(String roleName) {
    try {
      Cache cache = cacheManager.getCache("roleIdByNameCacheV2");
      if (cache != null) {
        Cache.ValueWrapper valueWrapper = cache.get(roleName.toLowerCase());
        if (valueWrapper != null && valueWrapper.get() != null) {
          log.debug("Cache hit for role name: {}", roleName);
          return (Integer) valueWrapper.get();
        }
      }
      log.debug("Cache miss for role name: {}", roleName);
      return null; // Indicates cache miss
    } catch (Exception e) {
      log.warn("Error accessing cache for role name: {}. Error: {}", roleName, e.getMessage());
      return null; // Fallback to direct call
    }
  }

  /**
   * Manually check if cache contains valid data and fallback if needed
   */
  private String getCachedRoleNameById(Integer roleId) {
    try {
      Cache cache = cacheManager.getCache("roleNameByIdCacheV2");
      if (cache != null) {
        Cache.ValueWrapper valueWrapper = cache.get(roleId);
        if (valueWrapper != null && valueWrapper.get() != null) {
          log.debug("Cache hit for role ID: {}", roleId);
          return (String) valueWrapper.get();
        }
      }
      log.debug("Cache miss for role ID: {}", roleId);
      return null; // Indicates cache miss
    } catch (Exception e) {
      log.warn("Error accessing cache for role ID: {}. Error: {}", roleId, e.getMessage());
      return null; // Fallback to direct call
    }
  }

  /**
   * Direct call to external service with retry mechanism
   */
  private Optional<Integer> fetchRoleIdByNameDirect(String roleName) {
    return fetchRoleIdByNameWithRetry(roleName, 3);
  }

  /**
   * Direct call to external service with retry mechanism
   */
  private Optional<String> fetchRoleNameByIdDirect(Integer roleId) {
    return fetchRoleNameByIdWithRetry(roleId, 3);
  }

  /**
   * Fetch role ID with retry mechanism
   */
  private Optional<Integer> fetchRoleIdByNameWithRetry(String roleName, int maxRetries) {
    for (int attempt = 1; attempt <= maxRetries; attempt++) {
      try {
        log.debug("Fetching role ID for name: {} (attempt {}/{})", roleName, attempt, maxRetries);
        ResponseEntity<Integer> response = roleClient.getRoleIdByName(roleName.trim());

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
          Integer roleId = response.getBody();
          log.debug("Successfully fetched role ID: {} for role name: {}", roleId, roleName);
          return Optional.of(roleId);
        } else {
          log.warn("Role not found for name: {}. Status: {} (attempt {}/{})",
              roleName, response.getStatusCode(), attempt, maxRetries);
          if (attempt == maxRetries) {
            return Optional.empty();
          }
        }
      } catch (Exception e) {
        log.error("Error fetching role ID for role name: {} (attempt {}/{}). Error: {}",
            roleName, attempt, maxRetries, e.getMessage());
        if (attempt == maxRetries) {
          return Optional.empty();
        }
        // Wait before retry
        try {
          Thread.sleep(1000 * attempt); // Exponential backoff
        } catch (InterruptedException ie) {
          Thread.currentThread().interrupt();
          return Optional.empty();
        }
      }
    }
    return Optional.empty();
  }

  /**
   * Fetch role name with retry mechanism
   */
  private Optional<String> fetchRoleNameByIdWithRetry(Integer roleId, int maxRetries) {
    for (int attempt = 1; attempt <= maxRetries; attempt++) {
      try {
        log.debug("Fetching role name for ID: {} (attempt {}/{})", roleId, attempt, maxRetries);
        ResponseEntity<String> response = roleClient.getRoleNameById(roleId);

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
          String roleName = response.getBody();
          log.debug("Successfully fetched role name: {} for role ID: {}", roleName, roleId);
          return Optional.of(roleName);
        } else {
          log.warn("Role not found for ID: {}. Status: {} (attempt {}/{})",
              roleId, response.getStatusCode(), attempt, maxRetries);
          if (attempt == maxRetries) {
            return Optional.empty();
          }
        }
      } catch (Exception e) {
        log.error("Error fetching role name for role ID: {} (attempt {}/{}). Error: {}",
            roleId, attempt, maxRetries, e.getMessage());
        if (attempt == maxRetries) {
          return Optional.empty();
        }
        // Wait before retry
        try {
          Thread.sleep(1000 * attempt); // Exponential backoff
        } catch (InterruptedException ie) {
          Thread.currentThread().interrupt();
          return Optional.empty();
        }
      }
    }
    return Optional.empty();
  }

  // ===== CACHED METHODS WITH FALLBACK =====

  /**
   * Cache role ID by name with manual fallback mechanism
   * Cache for 24 hours since roles rarely change
   */
  public Optional<Integer> getRoleIdByNameCached(String roleName) {
    if (roleName == null || roleName.trim().isEmpty()) {
      log.warn("Role name is null or empty");
      return Optional.empty();
    }
    Integer value = getRoleIdByNameValueCached(roleName.trim());
    return Optional.ofNullable(value);
  }

  /**
   * Cache role name by ID with manual fallback mechanism
   * Cache for 24 hours since roles rarely change
   */
  public Optional<String> getRoleNameByIdCached(Integer roleId) {
    if (roleId == null) {
      log.warn("Role ID is null");
      return Optional.empty();
    }
    String value = getRoleNameByIdValueCached(roleId);
    return Optional.ofNullable(value);
  }

  /**
   * Get role ID by name with cache check and manual fallback
   * This method provides explicit cache control and fallback
   */
  public Optional<Integer> getRoleIdByNameWithFallback(String roleName) {
    if (roleName == null || roleName.trim().isEmpty()) {
      log.warn("Role name is null or empty");
      return Optional.empty();
    }

    // First try to get from cache manually
    Integer cached = getCachedRoleIdByName(roleName);
    if (cached != null) {
      return Optional.of(cached);
    }

    // Cache miss or error - fetch directly and update cache
    Optional<Integer> result = fetchRoleIdByNameDirect(roleName.trim());
    if (result.isPresent()) {
      // Manually put into cache
      try {
        Cache cache = cacheManager.getCache("roleIdByNameCacheV2");
        if (cache != null) {
          cache.put(roleName.toLowerCase(), result.get());
          log.debug("Manually cached role ID: {} for role name: {}", result.get(), roleName);
        }
      } catch (Exception e) {
        log.warn("Failed to manually cache role ID for name: {}. Error: {}", roleName, e.getMessage());
      }
    }
    return result;
  }

  /**
   * Get role name by ID with cache check and manual fallback
   * This method provides explicit cache control and fallback
   */
  public Optional<String> getRoleNameByIdWithFallback(Integer roleId) {
    if (roleId == null) {
      log.warn("Role ID is null");
      return Optional.empty();
    }

    // First try to get from cache manually
    String cached = getCachedRoleNameById(roleId);
    if (cached != null) {
      return Optional.of(cached);
    }

    // Cache miss or error - fetch directly and update cache
    Optional<String> result = fetchRoleNameByIdDirect(roleId);
    if (result.isPresent()) {
      // Manually put into cache
      try {
        Cache cache = cacheManager.getCache("roleNameByIdCacheV2");
        if (cache != null) {
          cache.put(roleId, result.get());
          log.debug("Manually cached role name: {} for role ID: {}", result.get(), roleId);
        }
      } catch (Exception e) {
        log.warn("Failed to manually cache role name for ID: {}. Error: {}", roleId, e.getMessage());
      }
    }
    return result;
  }

  /**
   * Cache role entity by name - using existing getRoleIdByName
   * Cache for 24 hours since roles rarely change
   */
  public Optional<Integer> getRoleByNameCached(String roleName) {
    // Delegate to getRoleIdByNameCached since we don't have a separate
    // getRoleByName endpoint
    return getRoleIdByNameCached(roleName);
  }

  // ===== CACHE EVICTION METHODS =====

  /**
   * Check cache health and refresh if needed
   */
  public void checkAndRefreshCache() {
    try {
      // Check if cache manager is available
      if (cacheManager == null) {
        log.error("Cache manager is null - cache system may be down");
        return;
      }

      Cache roleIdCache = cacheManager.getCache("roleIdByNameCacheV2");
      Cache roleNameCache = cacheManager.getCache("roleNameByIdCacheV2");

      if (roleIdCache == null || roleNameCache == null) {
        log.error("One or more caches are null - Redis may be down");
        return;
      }

      log.info("Cache health check passed - all caches are available");

    } catch (Exception e) {
      log.error("Cache health check failed: {}", e.getMessage(), e);
    }
  }

  /**
   * Force refresh specific role data in cache
   */
  public void forceRefreshRoleById(Integer roleId) {
    if (roleId == null) {
      log.warn("Cannot refresh cache - role ID is null");
      return;
    }

    try {
      // Evict existing cache
      evictRoleByIdCache(roleId);

      // Fetch fresh data
      Optional<String> freshData = fetchRoleNameByIdDirect(roleId);
      if (freshData.isPresent()) {
        // Manually put fresh data into cache
        Cache cache = cacheManager.getCache("roleNameByIdCacheV2");
        if (cache != null) {
          cache.put(roleId, freshData.get());
          log.info("Force refreshed cache for role ID: {} with fresh data: {}", roleId, freshData.get());
        }
      } else {
        log.warn("No fresh data available for role ID: {}", roleId);
      }
    } catch (Exception e) {
      log.error("Failed to force refresh cache for role ID: {}. Error: {}", roleId, e.getMessage(), e);
    }
  }

  /**
   * Force refresh specific role data in cache by name
   */
  public void forceRefreshRoleByName(String roleName) {
    if (roleName == null || roleName.trim().isEmpty()) {
      log.warn("Cannot refresh cache - role name is null or empty");
      return;
    }

    try {
      // Evict existing cache
      evictRoleByNameCache(roleName);

      // Fetch fresh data
      Optional<Integer> freshData = fetchRoleIdByNameDirect(roleName.trim());
      if (freshData.isPresent()) {
        // Manually put fresh data into cache
        Cache cache = cacheManager.getCache("roleIdByNameCacheV2");
        if (cache != null) {
          cache.put(roleName.toLowerCase(), freshData.get());
          log.info("Force refreshed cache for role name: {} with fresh data: {}", roleName, freshData.get());
        }
      } else {
        log.warn("No fresh data available for role name: {}", roleName);
      }
    } catch (Exception e) {
      log.error("Failed to force refresh cache for role name: {}. Error: {}", roleName, e.getMessage(), e);
    }
  }

  /**
   * Evict role cache by name
   */
  @CacheEvict(value = { "roleIdByNameCache", "roleByNameCache",
      "roleIdByNameCacheV2" }, key = "#roleName.toLowerCase()")
  public void evictRoleByNameCache(String roleName) {
    log.debug("Evicting role cache for role name: {}", roleName);
  }

  /**
   * Evict role cache by ID
   */
  @CacheEvict(value = { "roleNameByIdCache", "roleNameByIdCacheV2" }, key = "#roleId")
  public void evictRoleByIdCache(Integer roleId) {
    log.debug("Evicting role cache for role ID: {}", roleId);
  }

  /**
   * Evict all role caches
   */
  @CacheEvict(value = { "roleIdByNameCache", "roleNameByIdCache", "roleByNameCache", "roleIdByNameCacheV2",
      "roleNameByIdCacheV2" }, allEntries = true)
  public void evictAllRoleCaches() {
    log.info("Evicting all role caches");
  }

  // ===== NEW RAW VALUE CACHED METHODS (avoid Optional in cache) =====

  /**
   * Stores Integer value in cache instead of Optional
   */
  @Cacheable(value = "roleIdByNameCacheV2", key = "#roleName.toLowerCase()")
  public Integer getRoleIdByNameValueCached(String roleName) {
    if (roleName == null || roleName.trim().isEmpty()) {
      log.warn("Role name is null or empty");
      return null;
    }
    Optional<Integer> result = fetchRoleIdByNameWithRetry(roleName.trim(), 3);
    return result.orElse(null);
  }

  /**
   * Stores String value in cache instead of Optional
   */
  @Cacheable(value = "roleNameByIdCacheV2", key = "#roleId")
  public String getRoleNameByIdValueCached(Integer roleId) {
    if (roleId == null) {
      log.warn("Role ID is null");
      return null;
    }
    Optional<String> result = fetchRoleNameByIdWithRetry(roleId, 3);
    return result.orElse(null);
  }
}
