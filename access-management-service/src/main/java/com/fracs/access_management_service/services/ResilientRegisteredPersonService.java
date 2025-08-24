package com.fracs.access_management_service.services;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fracs.access_management_service.model.dtos.ControlPointRuleInput;
import com.fracs.access_management_service.model.dtos.SecurityGuardInfoDTO;
import com.fracs.access_management_service.model.requests.RegisteredPersonExcelData;
import com.fracs.access_management_service.model.responses.RegisteredPersonDTOResponse;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.common.cache.CacheService;
import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.dtos.RegisteredPersonDTO;
import vn.edu.fpt.model.requests.RegisteredPersonRequest;
import vn.edu.fpt.model.responses.BaseResponse;

/**
 * Enhanced RegisteredPersonService with Redis fallback mechanism
 * This service wraps the original RegisteredPersonServiceRefactored and adds
 * caching with automatic fallback and comprehensive error protection
 * 
 * PROTECTION MECHANISMS:
 * 1. Redis Availability Check: Always check if Redis is available before
 * attempting cache operations
 * 2. Automatic Fallback: If Redis fails, automatically fall back to direct
 * database calls
 * 3. Serialization Error Handling: Specifically handle ClassCastException and
 * other serialization issues
 * 4. Corrupted Cache Eviction: Automatically evict corrupted cache entries when
 * serialization fails
 * 5. Safe Cache Eviction: Cache eviction failures don't break the main
 * operations
 * 6. No Page Object Caching: Avoid caching complex Page objects that cause
 * serialization issues
 * 7. Defensive Programming: All cache operations are wrapped in try-catch
 * blocks
 * 8. Graceful Degradation: Service continues to work even when Redis is
 * completely unavailable
 * 
 * This ensures the application remains functional regardless of Redis state
 */
@Service("resilientRegisteredPersonService")
@Slf4j
public class ResilientRegisteredPersonService implements IRegisteredPersonService {

    @Autowired
    @Qualifier("registeredPersonServiceRefactored")
    private IRegisteredPersonService originalService;

    @Autowired
    @Qualifier("accessManagementCacheService")
    private CacheService cacheService;

    // Cache TTL constants
    private static final long LONG_CACHE_TTL = 3600; // 1 hour
    private static final long SHORT_CACHE_TTL = 300; // 5 minutes

    // Cache key prefixes
    private static final String CACHE_PREFIX = "access_management:";
    private static final String ACCESSIBLE_CONTROL_POINTS_PREFIX = CACHE_PREFIX + "accessible_cp:";
    private static final String CUSTOMER_PACKAGE_INFO_PREFIX = CACHE_PREFIX + "customer_pkg_info:";

    @Override
    public Page<RegisteredPersonDTO> getAllRegisteredPersons(Pageable pageable) {
        // Don't cache paginated results with all persons (too large and dynamic)
        return originalService.getAllRegisteredPersons(pageable);
    }

    @Override
    public Optional<RegisteredPersonDTO> getRegisteredPersonById(Long id) {
        // Don't cache individual DTOs as they can have serialization issues with Redis
        // The database query is already fast and individual lookups are less critical
        // to cache
        return originalService.getRegisteredPersonById(id);
    }

    @Override
    public Page<RegisteredPersonDTO> getRegisteredPersonsByCustomerPackageId(Long customerPackageId,
            Pageable pageable) {
        // Don't cache paginated results as Page objects don't serialize well in Redis
        // and paginated results are dynamic and change frequently
        return originalService.getRegisteredPersonsByCustomerPackageId(customerPackageId, pageable);
    }

    @Override
    public Page<RegisteredPersonDTO> searchRegisteredPersons(String fullName, String identifierCode, String role,
            Long customerPackageId, Long controlPointId,
            Boolean isActive, String phone, Pageable pageable) {
        // Don't cache search results as Page objects don't serialize well in Redis
        // and search results are dynamic and change frequently
        return originalService.searchRegisteredPersons(fullName, identifierCode, role,
                customerPackageId, controlPointId,
                isActive, phone, pageable);
    }

    @Override
    public RegisteredPersonDTOResponse createRegisteredPerson(RegisteredPersonRequest request, Long customerPackageId) {
        RegisteredPersonDTOResponse result = originalService.createRegisteredPerson(request, customerPackageId);

        // Evict related cache entries
        evictPersonRelatedCaches(customerPackageId, null);

        log.debug("Created registered person and evicted related caches");
        return result;
    }

    @Override
    public void createRegisteredPersonFromExcel(RegisteredPersonExcelData excelData, Long customerPackageId) {
        originalService.createRegisteredPersonFromExcel(excelData, customerPackageId);

        // Evict related cache entries
        evictPersonRelatedCaches(customerPackageId, null);

        log.debug("Created registered person from Excel and evicted related caches");
    }

    @Override
    public RegisteredPersonDTO updateRegisteredPerson(Long id, RegisteredPersonRequest request,
            Long customerPackageId) {
        RegisteredPersonDTO result = originalService.updateRegisteredPerson(id, request, customerPackageId);

        // Evict related cache entries
        evictPersonRelatedCaches(customerPackageId, id);

        log.debug("Updated registered person and evicted related caches: {}", id);
        return result;
    }

    @Override
    public void deactiveRegisteredPerson(Long id) {
        originalService.deactiveRegisteredPerson(id);

        // Evict cache for this person
        evictPersonCache(id);

        log.debug("Deactivated registered person and evicted cache: {}", id);
    }

    @Override
    public void reactivateRegisteredPerson(Long id) {
        originalService.reactivateRegisteredPerson(id);

        // Evict cache for this person
        evictPersonCache(id);

        log.debug("Reactivated registered person and evicted cache: {}", id);
    }

    @Override
    public void softDeleteRegisteredPerson(Long id) {
        originalService.softDeleteRegisteredPerson(id);

        // Evict cache for this person
        evictPersonCache(id);

        log.debug("Soft deleted registered person and evicted cache: {}", id);
    }

    @Override
    public RegisteredPersonDTO restoreRegisteredPerson(Long id, MultipartFile[] faceImageFiles) {
        RegisteredPersonDTO result = originalService.restoreRegisteredPerson(id, faceImageFiles);

        // Evict cache for this person
        evictPersonCache(id);

        log.debug("Restored registered person and evicted cache: {}", id);
        return result;
    }

    @Override
    public RegisteredPersonDTO findPersonByFaceImage(byte[] imageBytes, Long currentCustomerPackageId) {
        // Don't cache face recognition results as they are dynamic and
        // security-sensitive
        return originalService.findPersonByFaceImage(imageBytes, currentCustomerPackageId);
    }

    @Override
    public RegisteredPersonDTO getByFaceId(String faceId) {
        // Don't cache individual DTOs as they can have serialization issues with Redis
        // Face ID lookups are already optimized and less critical to cache
        return originalService.getByFaceId(faceId);
    }

    @Override
    public List<RegisteredPersonDTO> getListByCustomerPackageId(Long customerPackageId) {
        // Don't cache lists of DTOs as they can have serialization issues with Redis
        // Database queries for lists are already optimized
        return originalService.getListByCustomerPackageId(customerPackageId);
    }

    @Override
    public List<ControlPointDTO> getAccessibleControlPoints(Long personId) {
        String cacheKey = ACCESSIBLE_CONTROL_POINTS_PREFIX + personId;

        return safeCacheGetOrFallback(
                cacheKey,
                () -> originalService.getAccessibleControlPoints(personId),
                new TypeReference<List<ControlPointDTO>>() {
                },
                LONG_CACHE_TTL,
                "accessible control points for person " + personId);
    }

    @Override
    public Map<String, Object> getCustomerPackageUserInfo(Long customerPackageId) {
        String cacheKey = CUSTOMER_PACKAGE_INFO_PREFIX + customerPackageId;

        return safeCacheGetOrFallback(
                cacheKey,
                () -> originalService.getCustomerPackageUserInfo(customerPackageId),
                new TypeReference<Map<String, Object>>() {
                },
                SHORT_CACHE_TTL,
                "customer package user info for " + customerPackageId);
    }

    @Override
    public ValidationResult validateControlPointRules(List<ControlPointRuleInput> controlPointRules) {
        // Don't cache validation results as they may be context-dependent
        return originalService.validateControlPointRules(controlPointRules);
    }

    @Override
    public Integer countByCustomerPackageId(Integer customerPackageId) {
        String cacheKey = CACHE_PREFIX + "count_by_customer:" + customerPackageId;

        return safeCacheGetOrFallback(
                cacheKey,
                () -> originalService.countByCustomerPackageId(customerPackageId),
                Integer.class,
                SHORT_CACHE_TTL,
                "person count for customer package " + customerPackageId);
    }

    @Override
    public Integer countByCustomerPackageIds(List<Integer> customerPackageIds) {
        // Don't cache multi-package counts as the cache key would be complex
        return originalService.countByCustomerPackageIds(customerPackageIds);
    }

    @Override
    public Page<SecurityGuardInfoDTO> getAllSecurityGuards(Long customerPackageId, Pageable pageable) {
        // Don't cache security guard info as it may contain sensitive data and changes
        // frequently
        return originalService.getAllSecurityGuards(customerPackageId, pageable);
    }

    @Override
    public BaseResponse createGuardAccountForPerson(Long personId, String email) {
        BaseResponse result = originalService.createGuardAccountForPerson(personId, email);

        // Evict cache for this person as their data has changed
        evictPersonCache(personId);

        log.debug("Created guard account and evicted cache: {}", personId);
        return result;
    }

    @Override
    public void deleteRegisteredPersonsByCustomerPackageId(Long customerPackageId) {
        try {
            originalService.deleteRegisteredPersonsByCustomerPackageId(customerPackageId);
            log.info("Successfully deleted registered persons for CustomerPackageID: {}", customerPackageId);
        } catch (Exception e) {
            log.error("Error deleting registered persons for CustomerPackageID: {}", customerPackageId, e);
            throw e;
        }
    }

    @Override
    public void deleteRegisteredPersonAndRelatedData(Long personId) {
        originalService.deleteRegisteredPersonAndRelatedData(personId);
        evictPersonCache(personId);
    }

    // =================== CACHE MANAGEMENT METHODS ===================

    /**
     * Evict cache entries related to a specific person
     * Protected against Redis failures
     */
    private void evictPersonCache(Long personId) {
        safeEvictCache(ACCESSIBLE_CONTROL_POINTS_PREFIX + personId);
    }

    /**
     * Public method to evict cache for a specific person
     * This allows other services to clear cache when person data changes
     */
    public void clearPersonCache(Long personId) {
        evictPersonCache(personId);
    }

    /**
     * Evict cache entries related to a customer package and optionally a specific
     * person
     * Protected against Redis failures
     */
    private void evictPersonRelatedCaches(Long customerPackageId, Long personId) {
        // Evict customer-related caches
        safeEvictCache(CUSTOMER_PACKAGE_INFO_PREFIX + customerPackageId);

        // Evict person-specific cache if provided
        if (personId != null) {
            evictPersonCache(personId);
        }
    }

    /**
     * Check if Redis is available with enhanced error protection
     * Returns false immediately if Redis is not accessible to avoid delays
     */
    public boolean isRedisAvailable() {
        try {
            return cacheService != null && cacheService.isRedisAvailable();
        } catch (Exception e) {
            log.warn("Error checking Redis availability - assuming Redis is not available: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Safe cache eviction - handles all possible Redis errors gracefully
     */
    private void safeEvictCache(String... cacheKeys) {
        if (!isRedisAvailable()) {
            log.debug("Redis not available, skipping cache eviction for keys: {}", (Object) cacheKeys);
            return;
        }

        try {
            cacheService.evictAll(cacheKeys);
            log.debug("Successfully evicted cache keys: {}", (Object) cacheKeys);
        } catch (Exception e) {
            log.warn("Failed to evict cache keys: {} - continuing without cache eviction", cacheKeys, e);
            // Don't throw exception - cache eviction failure shouldn't break the operation
        }
    }

    /**
     * Safe cache get operation with comprehensive error handling
     */
    private <T> T safeCacheGetOrFallback(String cacheKey, java.util.function.Supplier<T> fallbackSupplier,
            Class<T> clazz, long ttl, String operationDescription) {
        // Check Redis availability first
        if (!isRedisAvailable()) {
            log.debug("Redis not available for {}, using direct service call", operationDescription);
            return fallbackSupplier.get();
        }

        try {
            T result = cacheService.getOrFallback(cacheKey, fallbackSupplier, clazz, ttl);
            log.debug("Successfully retrieved {} from cache/fallback", operationDescription);
            return result;

        } catch (ClassCastException e) {
            log.warn("Redis serialization error for {}: {}. Evicting cache and using direct call",
                    operationDescription, e.getMessage());
            safeEvictCache(cacheKey);
            return fallbackSupplier.get();

        } catch (Exception e) {
            log.warn("Error retrieving {} from cache: {}. Falling back to direct service call",
                    operationDescription, e.getMessage());
            return fallbackSupplier.get();
        }
    }

    /**
     * Safe cache get operation for complex types with TypeReference
     */
    private <T> T safeCacheGetOrFallback(String cacheKey, java.util.function.Supplier<T> fallbackSupplier,
            TypeReference<T> typeRef, long ttl, String operationDescription) {
        // Check Redis availability first
        if (!isRedisAvailable()) {
            log.debug("Redis not available for {}, using direct service call", operationDescription);
            return fallbackSupplier.get();
        }

        try {
            T result = cacheService.getOrFallback(cacheKey, fallbackSupplier, typeRef, ttl);
            log.debug("Successfully retrieved {} from cache/fallback", operationDescription);
            return result;

        } catch (ClassCastException e) {
            log.warn("Redis serialization error for {}: {}. Evicting cache and using direct call",
                    operationDescription, e.getMessage());
            safeEvictCache(cacheKey);
            return fallbackSupplier.get();

        } catch (Exception e) {
            log.warn("Error retrieving {} from cache: {}. Falling back to direct service call",
                    operationDescription, e.getMessage());
            return fallbackSupplier.get();
        }
    }
}
