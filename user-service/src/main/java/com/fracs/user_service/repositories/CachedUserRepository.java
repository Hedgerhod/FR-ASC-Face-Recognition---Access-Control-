package com.fracs.user_service.repositories;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.type.TypeReference;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.common.cache.CacheService;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;
import vn.edu.fpt.model.entities.User;

/**
 * Cached wrapper for IUserRepository to provide caching at the repository layer
 * This ensures we cache raw data from database rather than service/controller
 * responses
 * Includes fallback mechanisms when cache fails or is stale
 */
@Repository
@Slf4j
public class CachedUserRepository {

  @Autowired
  private IUserRepository userRepository;

  @Autowired
  private CacheManager cacheManager;

  @Autowired(required = false)
  @Qualifier("commonCacheService")
  private CacheService cacheService;

  @Autowired(required = false)
  @Qualifier("cacheRedisTemplate")
  private RedisTemplate<String, Object> redisTemplate;

  /**
   * Cache users list with all filters
   * Cache key includes all filter parameters to ensure proper cache isolation
   */
  // Manual caching to ensure proper typing for Page results
  public Page<UserSimplifiedDTO> findAllUsersWithRoleFilterCached(
      String search,
      String fullName,
      String companyName,
      String representativeName,
      String email,
      String phone,
      String roleName,
      Boolean isActive,
      Pageable pageable) {
    // If CacheService is unavailable, fall back to DB directly
    if (cacheService == null) {
      return userRepository.findAllUsersWithRoleFilter(
          search, fullName, companyName, representativeName,
          email, phone, roleName, isActive, pageable);
    }

    String cacheKey = buildUsersListCacheKey(search, fullName, companyName, representativeName, email, phone,
        roleName, isActive, pageable);

    // 30 minutes TTL for users list
    long ttlSeconds = 30 * 60;

    TypeReference<PageImpl<UserSimplifiedDTO>> typeRef = new TypeReference<PageImpl<UserSimplifiedDTO>>() {
    };

    return cacheService.getOrFallback(
        cacheKey,
        () -> {
          Page<UserSimplifiedDTO> page = userRepository.findAllUsersWithRoleFilter(
              search, fullName, companyName, representativeName,
              email, phone, roleName, isActive, pageable);
          // Convert to concrete PageImpl for stable JSON typing
          return new PageImpl<>(page.getContent(), pageable, page.getTotalElements());
        },
        typeRef,
        ttlSeconds);
  }

  /**
   * Cache user by ID
   */
  @Cacheable(value = "userCache", key = "#userId")
  public Optional<User> findByIdCached(UUID userId) {
    return userRepository.findById(userId);
  }

  /**
   * Cache user by username
   */
  @Cacheable(value = "userByUsernameCache", key = "#username")
  public Optional<User> findByUsernameCached(String username) {

    return userRepository.findByUsername(username);
  }

  /**
   * Cache user by email
   */
  @Cacheable(value = "userByEmailCache", key = "#email")
  public Optional<User> findByEmailCached(String email) {

    return userRepository.findByEmail(email);
  }

  /**
   * Cache user by person ID
   */
  @Cacheable(value = "userByPersonIdCache", key = "#personId")
  public Optional<User> findByPersonIdCached(Integer personId) {

    return userRepository.findByPersonId_Id(personId);
  }

  /**
   * Cache users by person IDs and role
   */
  @Cacheable(value = "usersByPersonIdsAndRoleCache", key = "{#personIds, #roleName}")
  public List<User> findByPersonIdInAndRolesNameCached(List<Integer> personIds, String roleName) {

    return userRepository.findByPersonIdInAndRolesName(personIds, roleName);
  }

  // ===== CACHE EVICTION METHODS =====

  /**
   * Evict user cache when user is updated
   */
  @CacheEvict(value = { "userCache", "userByUsernameCache", "userByEmailCache",
      "userByPersonIdCache" }, key = "#userId")
  public void evictUserCache(UUID userId) {

  }

  /**
   * Evict users list cache when any user is modified
   * This ensures the paginated results are refreshed
   */
  @CacheEvict(value = "usersCache", allEntries = true)
  public void evictUsersListCache() {

    // Best-effort eviction of manual cache keys when RedisTemplate is available
    try {
      if (redisTemplate != null) {
        Set<String> keys = redisTemplate.keys("usersCache:*");
        if (keys != null && !keys.isEmpty()) {
          redisTemplate.delete(keys);
          log.info("Deleted {} usersCache keys via pattern", keys.size());
        }
      }
    } catch (Exception e) {
      log.warn("Pattern-based eviction for usersCache failed: {}", e.getMessage());
    }
  }

  /**
   * Evict specific user caches by username
   */
  @CacheEvict(value = "userByUsernameCache", key = "#username")
  public void evictUserByUsernameCache(String username) {

  }

  /**
   * Evict specific user caches by email
   */
  @CacheEvict(value = "userByEmailCache", key = "#email")
  public void evictUserByEmailCache(String email) {

  }

  /**
   * Evict all user-related caches
   */
  @CacheEvict(value = { "userCache", "userByUsernameCache", "userByEmailCache", "userByPersonIdCache", "usersCache",
      "usersByPersonIdsAndRoleCache" }, allEntries = true)
  public void evictAllUserCaches() {
    log.info("Evicting all user-related caches");
  }

  // ===== DELEGATE METHODS (non-cached) =====

  public boolean existsByUsername(String username) {
    return userRepository.existsByUsername(username);
  }

  public boolean existsByEmail(String email) {
    return userRepository.existsByEmail(email);
  }

  public boolean existsByPersonId(Integer personId) {
    return userRepository.existsByPersonId(personId);
  }

  public boolean existsByEmailAndPersonIdNot(String email, Integer personId) {
    return userRepository.existsByEmailAndPersonIdNot(email, personId);
  }

  public User save(User user) {
    User savedUser = userRepository.save(user);
    // Evict caches when user is saved
    evictUsersListCache();
    if (savedUser.getId() != null) {
      evictUserCache(savedUser.getId());
    }
    if (savedUser.getUsername() != null) {
      evictUserByUsernameCache(savedUser.getUsername());
    }
    if (savedUser.getEmail() != null) {
      evictUserByEmailCache(savedUser.getEmail());
    }
    return savedUser;
  }

  public void delete(User user) {
    userRepository.delete(user);
    // Evict caches when user is deleted
    evictUsersListCache();
    if (user.getId() != null) {
      evictUserCache(user.getId());
    }
    if (user.getUsername() != null) {
      evictUserByUsernameCache(user.getUsername());
    }
    if (user.getEmail() != null) {
      evictUserByEmailCache(user.getEmail());
    }
  }

  public int updateUserStatus(UUID userId, boolean status, java.time.Instant updateTime) {
    int result = userRepository.updateUserStatus(userId, status, updateTime);
    if (result > 0) {
      // Evict caches when user status is updated
      evictUsersListCache();
      evictUserCache(userId);
    }
    return result;
  }

  // ===== INTERNALS =====

  private String safe(String s) {
    return s == null ? "" : s.trim().toLowerCase();
  }

  private String buildUsersListCacheKey(String search,
      String fullName,
      String companyName,
      String representativeName,
      String email,
      String phone,
      String roleName,
      Boolean isActive,
      Pageable pageable) {
    StringBuilder sb = new StringBuilder("usersCache:");
    sb.append("p=").append(pageable == null ? 0 : pageable.getPageNumber())
        .append("|s=").append(pageable == null ? 20 : pageable.getPageSize())
        .append("|q=").append(safe(search))
        .append("|fn=").append(safe(fullName))
        .append("|cn=").append(safe(companyName))
        .append("|rn=").append(safe(representativeName))
        .append("|em=").append(safe(email))
        .append("|ph=").append(safe(phone))
        .append("|role=").append(safe(roleName))
        .append("|act=").append(isActive == null ? "" : isActive);
    return sb.toString();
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

      Cache usersCache = cacheManager.getCache("usersCache");
      Cache userCache = cacheManager.getCache("userCache");
      Cache userByUsernameCache = cacheManager.getCache("userByUsernameCache");
      Cache userByEmailCache = cacheManager.getCache("userByEmailCache");

      if (usersCache == null || userCache == null || userByUsernameCache == null || userByEmailCache == null) {
        log.error("One or more user caches are null - Redis may be down");
        return;
      }

      log.info("User cache health check passed - all caches are available");

    } catch (Exception e) {
      log.error("User cache health check failed: {}", e.getMessage(), e);
    }
  }

  /**
   * Get user by ID with manual fallback when cache fails
   */
  public Optional<User> findByIdWithFallback(UUID userId) {
    if (userId == null) {
      log.warn("User ID is null");
      return Optional.empty();
    }

    try {
      // Try cache first
      Cache cache = cacheManager.getCache("userCache");
      if (cache != null) {
        Cache.ValueWrapper valueWrapper = cache.get(userId);
        if (valueWrapper != null && valueWrapper.get() != null) {

          @SuppressWarnings("unchecked")
          Optional<User> cachedResult = (Optional<User>) valueWrapper.get();
          return cachedResult;
        }
      }

      // Cache miss or error - fetch directly from database

      Optional<User> result = userRepository.findById(userId);

      // Manually cache the result
      if (cache != null && result != null) {
        try {
          cache.put(userId, result);

        } catch (Exception e) {
          log.warn("Failed to manually cache user for ID: {}. Error: {}", userId, e.getMessage());
        }
      }

      return result;

    } catch (Exception e) {
      log.error("Error in fallback user lookup for ID: {}. Error: {}", userId, e.getMessage(), e);
      // Last resort - direct database call
      try {
        return userRepository.findById(userId);
      } catch (Exception dbError) {
        log.error("Database fallback also failed for user ID: {}. Error: {}", userId, dbError.getMessage());
        return Optional.empty();
      }
    }
  }

  /**
   * Get user by username with manual fallback when cache fails
   */
  public Optional<User> findByUsernameWithFallback(String username) {
    if (username == null || username.trim().isEmpty()) {
      log.warn("Username is null or empty");
      return Optional.empty();
    }

    try {
      // Try cache first
      Cache cache = cacheManager.getCache("userByUsernameCache");
      if (cache != null) {
        Cache.ValueWrapper valueWrapper = cache.get(username.toLowerCase());
        if (valueWrapper != null && valueWrapper.get() != null) {

          @SuppressWarnings("unchecked")
          Optional<User> cachedResult = (Optional<User>) valueWrapper.get();
          return cachedResult;
        }
      }

      // Cache miss or error - fetch directly from database

      Optional<User> result = userRepository.findByUsername(username.trim());

      // Manually cache the result
      if (cache != null && result != null) {
        try {
          cache.put(username.toLowerCase(), result);

        } catch (Exception e) {
          log.warn("Failed to manually cache user for username: {}. Error: {}", username, e.getMessage());
        }
      }

      return result;

    } catch (Exception e) {
      log.error("Error in fallback user lookup for username: {}. Error: {}", username, e.getMessage(), e);
      // Last resort - direct database call
      try {
        return userRepository.findByUsername(username.trim());
      } catch (Exception dbError) {
        log.error("Database fallback also failed for username: {}. Error: {}", username, dbError.getMessage());
        return Optional.empty();
      }
    }
  }

  /**
   * Force refresh specific user data in cache
   */
  public void forceRefreshUserById(UUID userId) {
    if (userId == null) {
      log.warn("Cannot refresh cache - user ID is null");
      return;
    }

    try {
      // Evict existing cache
      evictUserCache(userId);

      // Fetch fresh data from database
      Optional<User> freshData = userRepository.findById(userId);
      if (freshData != null) {
        // Manually put fresh data into cache
        Cache cache = cacheManager.getCache("userCache");
        if (cache != null) {
          cache.put(userId, freshData);
          log.info("Force refreshed cache for user ID: {} with fresh data", userId);
        }
      } else {
        log.warn("No fresh data available for user ID: {}", userId);
      }
    } catch (Exception e) {
      log.error("Failed to force refresh cache for user ID: {}. Error: {}", userId, e.getMessage(), e);
    }
  }
}
