package com.fracs.access_control_service.repositories;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;

import com.fracs.access_control_service.clients.RoleClient;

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

  /**
   * Cache role ID by name
   * Cache for 24 hours since roles rarely change
   */
  @Cacheable(value = "roleIdByNameCache", key = "#roleName.toLowerCase()")
  public Optional<Integer> getRoleIdByNameCached(String roleName) {
    try {
      if (roleName == null || roleName.trim().isEmpty()) {
        log.warn("Role name is null or empty");
        return Optional.empty();
      }

      log.debug("Cache miss - fetching role ID for role name from user-service: {}", roleName);
      ResponseEntity<Integer> response = roleClient.getRoleIdByName(roleName.trim());

      if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
        Integer roleId = response.getBody();
        log.debug("Successfully fetched role ID: {} for role name: {}", roleId, roleName);
        return Optional.of(roleId);
      } else {
        log.warn("Role not found for name: {}. Status: {}", roleName, response.getStatusCode());
        return Optional.empty();
      }

    } catch (Exception e) {
      log.error("Error fetching role ID for role name: {}. Error: {}", roleName, e.getMessage(), e);
      return Optional.empty();
    }
  }

  /**
   * Cache role name by ID
   * Cache for 24 hours since roles rarely change
   */
  @Cacheable(value = "roleNameByIdCache", key = "#roleId")
  public Optional<String> getRoleNameByIdCached(Integer roleId) {
    try {
      if (roleId == null) {
        log.warn("Role ID is null");
        return Optional.empty();
      }

      log.debug("Cache miss - fetching role name for role ID from user-service: {}", roleId);
      ResponseEntity<String> response = roleClient.getRoleNameById(roleId);

      if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
        String roleName = response.getBody();
        log.debug("Successfully fetched role name: {} for role ID: {}", roleName, roleId);
        return Optional.of(roleName);
      } else {
        log.warn("Role not found for ID: {}. Status: {}", roleId, response.getStatusCode());
        return Optional.empty();
      }

    } catch (Exception e) {
      log.error("Error fetching role name for role ID: {}. Error: {}", roleId, e.getMessage(), e);
      return Optional.empty();
    }
  }

  /**
   * Cache role entity by name - using existing getRoleIdByName
   * Cache for 24 hours since roles rarely change
   */
  @Cacheable(value = "roleByNameCache", key = "#roleName.toLowerCase()")
  public Optional<Integer> getRoleByNameCached(String roleName) {
    // Delegate to getRoleIdByNameCached since we don't have a separate
    // getRoleByName endpoint
    return getRoleIdByNameCached(roleName);
  }

  // ===== CACHE EVICTION METHODS =====

  /**
   * Evict role cache by name
   */
  @CacheEvict(value = { "roleIdByNameCache", "roleByNameCache" }, key = "#roleName.toLowerCase()")
  public void evictRoleByNameCache(String roleName) {
    log.debug("Evicting role cache for role name: {}", roleName);
  }

  /**
   * Evict role cache by ID
   */
  @CacheEvict(value = "roleNameByIdCache", key = "#roleId")
  public void evictRoleByIdCache(Integer roleId) {
    log.debug("Evicting role cache for role ID: {}", roleId);
  }

  /**
   * Evict all role caches
   */
  @CacheEvict(value = { "roleIdByNameCache", "roleNameByIdCache", "roleByNameCache" }, allEntries = true)
  public void evictAllRoleCaches() {
    log.info("Evicting all role caches");
  }

  // ===== FALLBACK AND CACHE HEALTH METHODS =====

  /**
   * Check cache health and refresh if needed
   */
  public void checkAndRefreshCache() {
    try {
      if (cacheManager == null) {
        log.error("Cache manager is null - cache system may be down");
        return;
      }

      Cache roleIdCache = cacheManager.getCache("roleIdByNameCache");
      Cache roleNameCache = cacheManager.getCache("roleNameByIdCache");

      if (roleIdCache == null || roleNameCache == null) {
        log.error("One or more role caches are null - Redis may be down");
        return;
      }

      log.info("Role cache health check passed - all caches are available");

    } catch (Exception e) {
      log.error("Role cache health check failed: {}", e.getMessage(), e);
    }
  }

  /**
   * Get role ID by name with cache check and manual fallback
   */
  public Optional<Integer> getRoleIdByNameWithFallback(String roleName) {
    if (roleName == null || roleName.trim().isEmpty()) {
      log.warn("Role name is null or empty");
      return Optional.empty();
    }

    try {
      // First try to get from cache manually
      Cache cache = cacheManager.getCache("roleIdByNameCache");
      if (cache != null) {
        Cache.ValueWrapper valueWrapper = cache.get(roleName.toLowerCase());
        if (valueWrapper != null && valueWrapper.get() != null) {
          log.debug("Cache hit for role name: {}", roleName);
          @SuppressWarnings("unchecked")
          Optional<Integer> cachedResult = (Optional<Integer>) valueWrapper.get();
          return cachedResult;
        }
      }

      // Cache miss or error - fetch directly
      log.debug("Cache miss for role name: {} - fetching from service", roleName);
      Optional<Integer> result = fetchRoleIdByNameWithRetry(roleName.trim(), 3);

      // Manually cache the result
      if (cache != null && result != null) {
        try {
          cache.put(roleName.toLowerCase(), result);
          log.debug("Manually cached role ID for name: {}", roleName);
        } catch (Exception e) {
          log.warn("Failed to manually cache role ID for name: {}. Error: {}", roleName, e.getMessage());
        }
      }

      return result;

    } catch (Exception e) {
      log.error("Error in fallback role lookup for name: {}. Error: {}", roleName, e.getMessage(), e);
      return fetchRoleIdByNameWithRetry(roleName.trim(), 1);
    }
  }

  /**
   * Fetch role ID with retry mechanism
   */
  private Optional<Integer> fetchRoleIdByNameWithRetry(String roleName, int maxRetries) {
    for (int attempt = 1; attempt <= maxRetries; attempt++) {
      try {
        log.debug("Fetching role ID for name: {} (attempt {}/{})", roleName, attempt, maxRetries);
        ResponseEntity<Integer> response = roleClient.getRoleIdByName(roleName);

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
      Optional<Integer> freshData = fetchRoleIdByNameWithRetry(roleName.trim(), 3);
      if (freshData.isPresent()) {
        // Manually put fresh data into cache
        Cache cache = cacheManager.getCache("roleIdByNameCache");
        if (cache != null) {
          cache.put(roleName.toLowerCase(), freshData);
          log.info("Force refreshed cache for role name: {} with fresh data: {}", roleName, freshData.get());
        }
      } else {
        log.warn("No fresh data available for role name: {}", roleName);
      }
    } catch (Exception e) {
      log.error("Failed to force refresh cache for role name: {}. Error: {}", roleName, e.getMessage(), e);
    }
  }
}
