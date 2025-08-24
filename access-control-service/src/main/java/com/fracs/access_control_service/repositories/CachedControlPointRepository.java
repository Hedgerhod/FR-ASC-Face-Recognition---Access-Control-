package com.fracs.access_control_service.repositories;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

import com.fracs.access_control_service.clients.ControlPointClient;
import com.fracs.access_control_service.model.cache.ControlPointCache;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.responses.ApiResponse;

/**
 * Cached wrapper for Control Point operations to provide caching at the
 * repository layer
 * This ensures we cache raw data rather than service responses
 * Includes fallback mechanisms when cache fails or is stale
 */
@Repository
@Slf4j
public class CachedControlPointRepository {

  @Autowired
  private ControlPointClient controlPointClient;

  @Autowired
  private CacheManager cacheManager;

  /**
   * Cache control point by ID
   * Cache for 2 hours since control points may change but not frequently
   */
  @Cacheable(value = "controlPoints", key = "#controlPointId")
  public ControlPointCache getControlPointByIdCached(Integer controlPointId) {
    try {
      log.debug("Cache miss - fetching control point from control point service: {}", controlPointId);
      ApiResponse<ControlPointDTO> response = controlPointClient.getControlPointById(controlPointId);
      ControlPointDTO dto = response.getData();

      if (dto != null) {
        ControlPointCache cache = toCache(dto);
        log.debug("Successfully fetched control point: {} for ID: {}", cache.getName(), controlPointId);
        return cache;
      } else {
        log.warn("Control point not found for ID: {}", controlPointId);
        return null;
      }
    } catch (Exception e) {
      log.error("Error fetching control point for ID: {}. Error: {}", controlPointId, e.getMessage(), e);
      return null;
    }
  }

  private ControlPointCache toCache(ControlPointDTO dto) {
    if (dto == null)
      return null;
    Integer cpkg = dto.getCustomerPackageID();
    return new ControlPointCache(
        dto.getId() != null ? dto.getId().intValue() : null,
        dto.getName(),
        dto.getDescription(),
        dto.getLocation(),
        cpkg);
  }

  private ControlPoint toEntity(ControlPointCache cache) {
    if (cache == null)
      return null;
    ControlPoint controlPoint = new ControlPoint();
    controlPoint.setId(cache.getId());
    controlPoint.setName(cache.getName());
    controlPoint.setDescription(cache.getDescription());
    controlPoint.setLocation(cache.getLocation());
    if (cache.getCustomerPackageId() != null) {
      vn.edu.fpt.model.entities.CustomerPackage pkg = new vn.edu.fpt.model.entities.CustomerPackage();
      pkg.setId(cache.getCustomerPackageId().intValue());
      controlPoint.setCustomerPackageID(pkg);
    }
    return controlPoint;
  }

  // ===== CACHE EVICTION METHODS =====

  /**
   * Evict control point cache by ID
   */
  @CacheEvict(value = "controlPoints", key = "#controlPointId")
  public void evictControlPointCache(Integer controlPointId) {
    log.debug("Evicting control point cache for ID: {}", controlPointId);
  }

  /**
   * Evict all control point caches
   */
  @CacheEvict(value = "controlPoints", allEntries = true)
  public void evictAllControlPointCaches() {
    log.info("Evicting all control point caches");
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

      Cache controlPointsCache = cacheManager.getCache("controlPoints");

      if (controlPointsCache == null) {
        log.error("Control points cache is null - Redis may be down");
        return;
      }

      log.info("Control point cache health check passed - cache is available");

    } catch (Exception e) {
      log.error("Control point cache health check failed: {}", e.getMessage(), e);
    }
  }

  /**
   * Get control point by ID with manual fallback when cache fails
   */
  public ControlPoint getControlPointByIdWithFallback(Integer controlPointId) {
    if (controlPointId == null) {
      log.warn("Control point ID is null");
      return null;
    }

    try {
      // Try cache first
      Cache cache = cacheManager.getCache("controlPoints");
      if (cache != null) {
        Cache.ValueWrapper valueWrapper = cache.get(controlPointId);
        if (valueWrapper != null && valueWrapper.get() != null) {
          log.debug("Cache hit for control point ID: {}", controlPointId);
          return toEntity((ControlPointCache) valueWrapper.get());
        }
      }

      // Cache miss or error - fetch directly from external service
      log.debug("Cache miss for control point ID: {} - fetching from service", controlPointId);
      ControlPoint result = fetchControlPointWithRetry(controlPointId, 3);

      // Manually cache the result (as slim cache DTO)
      if (cache != null && result != null) {
        try {
          // Reconstruct a ControlPointCache DTO out of the entity fields
          ControlPointCache cacheDto = new ControlPointCache(
              result.getId(),
              result.getName(),
              result.getDescription(),
              result.getLocation(),
              result.getCustomerPackageID() != null ? result.getCustomerPackageID().getId() : null);
          cache.put(controlPointId, cacheDto);
          log.debug("Manually cached control point for ID: {}", controlPointId);
        } catch (Exception e) {
          log.warn("Failed to manually cache control point for ID: {}. Error: {}", controlPointId, e.getMessage());
        }
      }

      return result;

    } catch (Exception e) {
      log.error("Error in fallback control point lookup for ID: {}. Error: {}", controlPointId, e.getMessage(), e);
      // Last resort - direct service call
      try {
        return fetchControlPointWithRetry(controlPointId, 1);
      } catch (Exception serviceError) {
        log.error("Service fallback also failed for control point ID: {}. Error: {}", controlPointId,
            serviceError.getMessage());
        return null;
      }
    }
  }

  /**
   * Fetch control point with retry mechanism
   */
  private ControlPoint fetchControlPointWithRetry(Integer controlPointId, int maxRetries) {
    for (int attempt = 1; attempt <= maxRetries; attempt++) {
      try {
        log.debug("Fetching control point for ID: {} (attempt {}/{})", controlPointId, attempt, maxRetries);
        ApiResponse<ControlPointDTO> response = controlPointClient.getControlPointById(controlPointId);
        ControlPointDTO dto = response.getData();

        if (dto != null) {
          ControlPoint controlPoint = toEntity(toCache(dto));
          log.debug("Successfully fetched control point: {} for ID: {}", controlPoint.getName(), controlPointId);
          return controlPoint;
        } else {
          log.warn("Control point not found for ID: {} (attempt {}/{})", controlPointId, attempt, maxRetries);
          if (attempt == maxRetries) {
            return null;
          }
        }
      } catch (Exception e) {
        log.error("Error fetching control point for ID: {} (attempt {}/{}). Error: {}",
            controlPointId, attempt, maxRetries, e.getMessage());
        if (attempt == maxRetries) {
          return null;
        }
        // Wait before retry
        try {
          Thread.sleep(1000 * attempt); // Exponential backoff
        } catch (InterruptedException ie) {
          Thread.currentThread().interrupt();
          return null;
        }
      }
    }
    return null;
  }

  /**
   * Force refresh specific control point data in cache
   */
  public void forceRefreshControlPointById(Integer controlPointId) {
    if (controlPointId == null) {
      log.warn("Cannot refresh cache - control point ID is null");
      return;
    }

    try {
      // Evict existing cache
      evictControlPointCache(controlPointId);

      // Fetch fresh data from service
      ControlPoint freshData = fetchControlPointWithRetry(controlPointId, 3);
      if (freshData != null) {
        // Manually put fresh data into cache
        Cache cache = cacheManager.getCache("controlPoints");
        if (cache != null) {
          ControlPointCache cacheDto = new ControlPointCache(
              freshData.getId(),
              freshData.getName(),
              freshData.getDescription(),
              freshData.getLocation(),
              freshData.getCustomerPackageID() != null ? freshData.getCustomerPackageID().getId() : null);
          cache.put(controlPointId, cacheDto);
          log.info("Force refreshed cache for control point ID: {} with fresh data", controlPointId);
        }
      } else {
        log.warn("No fresh data available for control point ID: {}", controlPointId);
      }
    } catch (Exception e) {
      log.error("Failed to force refresh cache for control point ID: {}. Error: {}", controlPointId, e.getMessage(), e);
    }
  }
}
