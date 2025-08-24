package com.fracs.payment_service.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.PaymentTransaction;

/**
 * Cached wrapper for IPaymentTransactionRepository to provide caching at the
 * repository layer
 * This ensures we cache raw data from database rather than service/controller
 * responses
 * Includes fallback mechanisms when cache fails or is stale
 */
@Repository
@Slf4j
public class CachedPaymentTransactionRepository {

  @Autowired
  private IPaymentTransactionRepository paymentTransactionRepository;

  @Autowired
  private CacheManager cacheManager;

  /**
   * Cache payment transactions with all filters
   * Cache key includes all filter parameters to ensure proper cache isolation
   */
  @Cacheable(value = "transactionsCache", key = "{#customerId, #pageable.pageNumber, #pageable.pageSize, #search, #status, #paymentMethod, #currency, #packageName, #startDate, #endDate, #minAmount, #maxAmount}")
  public Page<PaymentTransaction> findByCustomerIdAndStatusInCompletedPendingWithFiltersCached(
      Integer customerId,
      Pageable pageable,
      String search,
      String status,
      String paymentMethod,
      String currency,
      String packageName,
      String startDate,
      String endDate,
      Double minAmount,
      Double maxAmount) {

    log.debug("Cache miss - fetching transactions from database for customer: {}, status: {}",
        customerId, status);

    return paymentTransactionRepository.findByCustomerIdAndStatusInCompletedPendingWithFilters(
        customerId, pageable, search, status, paymentMethod, currency,
        packageName, startDate, endDate, minAmount, maxAmount);
  }

  /**
   * Cache payment transaction by ID
   */
  @Cacheable(value = "paymentTransactionCache", key = "#id")
  public Optional<PaymentTransaction> findByIdCached(String id) {
    log.debug("Cache miss - fetching payment transaction by ID: {}", id);
    return paymentTransactionRepository.findById(id);
  }

  /**
   * Cache payment transaction by gateway ID
   */
  @Cacheable(value = "paymentTransactionByGatewayIdCache", key = "#paymentGatewayId")
  public Optional<PaymentTransaction> findByPaymentGatewayIdCached(String paymentGatewayId) {
    log.debug("Cache miss - fetching payment transaction by gateway ID: {}", paymentGatewayId);
    return paymentTransactionRepository.findByPaymentGatewayId(paymentGatewayId);
  }

  /**
   * Cache payment transactions by customer ID
   */
  @Cacheable(value = "paymentTransactionsByCustomerIdCache", key = "#customerId")
  public List<PaymentTransaction> findByCustomerIdOrderByCreatedAtDescCached(Integer customerId) {
    log.debug("Cache miss - fetching payment transactions by customer ID: {}", customerId);
    return paymentTransactionRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
  }

  /**
   * Cache payment transactions by customer package ID
   */
  @Cacheable(value = "paymentTransactionsByCustomerPackageIdCache", key = "#customerPackageId")
  public List<PaymentTransaction> findByCustomerPackageIdOrderByCreatedAtDescCached(Integer customerPackageId) {
    log.debug("Cache miss - fetching payment transactions by customer package ID: {}", customerPackageId);
    return paymentTransactionRepository.findByCustomerPackageIdOrderByCreatedAtDesc(customerPackageId);
  }

  /**
   * Cache pending payments for a customer
   */
  @Cacheable(value = "pendingPaymentsByCustomerIdCache", key = "#customerId")
  public List<PaymentTransaction> findCancellablePaymentsByCustomerIdCached(Integer customerId) {
    log.debug("Cache miss - fetching pending payments by customer ID: {}", customerId);
    return paymentTransactionRepository.findCancellablePaymentsByCustomerId(customerId);
  }

  // ===== CACHE EVICTION METHODS =====

  /**
   * Evict payment transaction cache when transaction is updated
   */
  @CacheEvict(value = { "paymentTransactionCache", "paymentTransactionByGatewayIdCache" }, key = "#transactionId")
  public void evictPaymentTransactionCache(String transactionId) {
    log.debug("Evicting payment transaction cache for transaction ID: {}", transactionId);
  }

  /**
   * Evict transactions list cache when any transaction is modified
   */
  @CacheEvict(value = "transactionsCache", allEntries = true)
  public void evictTransactionsListCache() {
    log.debug("Evicting all transactions list cache entries");
  }

  /**
   * Evict customer-specific caches
   */
  @CacheEvict(value = { "paymentTransactionsByCustomerIdCache",
      "pendingPaymentsByCustomerIdCache" }, key = "#customerId")
  public void evictCustomerTransactionCaches(Integer customerId) {
    log.debug("Evicting transaction caches for customer ID: {}", customerId);
  }

  /**
   * Evict customer package specific cache
   */
  @CacheEvict(value = "paymentTransactionsByCustomerPackageIdCache", key = "#customerPackageId")
  public void evictCustomerPackageTransactionCache(Integer customerPackageId) {
    log.debug("Evicting transaction cache for customer package ID: {}", customerPackageId);
  }

  /**
   * Evict all payment transaction caches
   */
  @CacheEvict(value = {
      "transactionsCache",
      "paymentTransactionCache",
      "paymentTransactionByGatewayIdCache",
      "paymentTransactionsByCustomerIdCache",
      "paymentTransactionsByCustomerPackageIdCache",
      "pendingPaymentsByCustomerIdCache"
  }, allEntries = true)
  public void evictAllPaymentTransactionCaches() {
    log.info("Evicting all payment transaction caches");
  }

  // ===== DELEGATE METHODS (non-cached) =====

  public boolean existsByPaymentGatewayId(String paymentGatewayId) {
    return paymentTransactionRepository.existsByPaymentGatewayId(paymentGatewayId);
  }

  public List<PaymentTransaction> findByStatus(String status) {
    return paymentTransactionRepository.findByStatus(status);
  }

  public List<PaymentTransaction> findAllPendingPayments() {
    return paymentTransactionRepository.findAllPendingPayments();
  }

  public boolean existsPendingPaymentByCustomerPackageId(Integer customerPackageId) {
    return paymentTransactionRepository.existsPendingPaymentByCustomerPackageId(customerPackageId);
  }

  public Optional<PaymentTransaction> findPendingPaymentByCustomerPackageId(Integer customerPackageId) {
    return paymentTransactionRepository.findPendingPaymentByCustomerPackageId(customerPackageId);
  }

  public long countPendingPaymentsByCustomerId(Integer customerId) {
    return paymentTransactionRepository.countPendingPaymentsByCustomerId(customerId);
  }

  public Optional<PaymentTransaction> findLatestCompletedPaymentByCustomerPackageId(Integer customerPackageId) {
    return paymentTransactionRepository.findLatestCompletedPaymentByCustomerPackageId(customerPackageId);
  }

  public PaymentTransaction getPaymentTransactionByTransactionId(String transactionId) {
    return paymentTransactionRepository.getPaymentTransactionByTransactionId(transactionId);
  }

  public PaymentTransaction save(PaymentTransaction paymentTransaction) {
    PaymentTransaction savedTransaction = paymentTransactionRepository.save(paymentTransaction);
    // Evict caches when transaction is saved
    evictTransactionsListCache();
    if (savedTransaction.getId() != null) {
      evictPaymentTransactionCache(savedTransaction.getId());
    }
    if (savedTransaction.getCustomer() != null && savedTransaction.getCustomer().getId() != null) {
      evictCustomerTransactionCaches(savedTransaction.getCustomer().getId());
    }
    if (savedTransaction.getCustomerPackage() != null && savedTransaction.getCustomerPackage().getId() != null) {
      evictCustomerPackageTransactionCache(savedTransaction.getCustomerPackage().getId());
    }
    return savedTransaction;
  }

  public void delete(PaymentTransaction paymentTransaction) {
    paymentTransactionRepository.delete(paymentTransaction);
    // Evict caches when transaction is deleted
    evictTransactionsListCache();
    if (paymentTransaction.getId() != null) {
      evictPaymentTransactionCache(paymentTransaction.getId());
    }
    if (paymentTransaction.getCustomer() != null && paymentTransaction.getCustomer().getId() != null) {
      evictCustomerTransactionCaches(paymentTransaction.getCustomer().getId());
    }
    if (paymentTransaction.getCustomerPackage() != null && paymentTransaction.getCustomerPackage().getId() != null) {
      evictCustomerPackageTransactionCache(paymentTransaction.getCustomerPackage().getId());
    }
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

      Cache transactionsCache = cacheManager.getCache("transactionsCache");
      Cache paymentTransactionCache = cacheManager.getCache("paymentTransactionCache");
      Cache paymentTransactionByGatewayIdCache = cacheManager.getCache("paymentTransactionByGatewayIdCache");

      if (transactionsCache == null || paymentTransactionCache == null || paymentTransactionByGatewayIdCache == null) {
        log.error("One or more payment transaction caches are null - Redis may be down");
        return;
      }

      log.info("Payment transaction cache health check passed - all caches are available");

    } catch (Exception e) {
      log.error("Payment transaction cache health check failed: {}", e.getMessage(), e);
    }
  }

  /**
   * Get payment transaction by ID with manual fallback when cache fails
   */
  public Optional<PaymentTransaction> findByIdWithFallback(String transactionId) {
    if (transactionId == null || transactionId.trim().isEmpty()) {
      log.warn("Transaction ID is null or empty");
      return Optional.empty();
    }

    try {
      // Try cache first
      Cache cache = cacheManager.getCache("paymentTransactionCache");
      if (cache != null) {
        Cache.ValueWrapper valueWrapper = cache.get(transactionId);
        if (valueWrapper != null && valueWrapper.get() != null) {
          log.debug("Cache hit for transaction ID: {}", transactionId);
          @SuppressWarnings("unchecked")
          Optional<PaymentTransaction> cachedResult = (Optional<PaymentTransaction>) valueWrapper.get();
          return cachedResult;
        }
      }

      // Cache miss or error - fetch directly from database
      log.debug("Cache miss for transaction ID: {} - fetching from database", transactionId);
      Optional<PaymentTransaction> result = paymentTransactionRepository.findById(transactionId.trim());

      // Manually cache the result
      if (cache != null && result != null) {
        try {
          cache.put(transactionId, result);
          log.debug("Manually cached transaction for ID: {}", transactionId);
        } catch (Exception e) {
          log.warn("Failed to manually cache transaction for ID: {}. Error: {}", transactionId, e.getMessage());
        }
      }

      return result;

    } catch (Exception e) {
      log.error("Error in fallback transaction lookup for ID: {}. Error: {}", transactionId, e.getMessage(), e);
      // Last resort - direct database call
      try {
        return paymentTransactionRepository.findById(transactionId.trim());
      } catch (Exception dbError) {
        log.error("Database fallback also failed for transaction ID: {}. Error: {}", transactionId,
            dbError.getMessage());
        return Optional.empty();
      }
    }
  }

  /**
   * Get payment transaction by gateway ID with manual fallback when cache fails
   */
  public Optional<PaymentTransaction> findByPaymentGatewayIdWithFallback(String paymentGatewayId) {
    if (paymentGatewayId == null || paymentGatewayId.trim().isEmpty()) {
      log.warn("Payment gateway ID is null or empty");
      return Optional.empty();
    }

    try {
      // Try cache first
      Cache cache = cacheManager.getCache("paymentTransactionByGatewayIdCache");
      if (cache != null) {
        Cache.ValueWrapper valueWrapper = cache.get(paymentGatewayId);
        if (valueWrapper != null && valueWrapper.get() != null) {
          log.debug("Cache hit for payment gateway ID: {}", paymentGatewayId);
          @SuppressWarnings("unchecked")
          Optional<PaymentTransaction> cachedResult = (Optional<PaymentTransaction>) valueWrapper.get();
          return cachedResult;
        }
      }

      // Cache miss or error - fetch directly from database
      log.debug("Cache miss for payment gateway ID: {} - fetching from database", paymentGatewayId);
      Optional<PaymentTransaction> result = paymentTransactionRepository
          .findByPaymentGatewayId(paymentGatewayId.trim());

      // Manually cache the result
      if (cache != null && result != null) {
        try {
          cache.put(paymentGatewayId, result);
          log.debug("Manually cached transaction for payment gateway ID: {}", paymentGatewayId);
        } catch (Exception e) {
          log.warn("Failed to manually cache transaction for payment gateway ID: {}. Error: {}", paymentGatewayId,
              e.getMessage());
        }
      }

      return result;

    } catch (Exception e) {
      log.error("Error in fallback transaction lookup for payment gateway ID: {}. Error: {}", paymentGatewayId,
          e.getMessage(), e);
      // Last resort - direct database call
      try {
        return paymentTransactionRepository.findByPaymentGatewayId(paymentGatewayId.trim());
      } catch (Exception dbError) {
        log.error("Database fallback also failed for payment gateway ID: {}. Error: {}", paymentGatewayId,
            dbError.getMessage());
        return Optional.empty();
      }
    }
  }

  /**
   * Force refresh specific transaction data in cache
   */
  public void forceRefreshTransactionById(String transactionId) {
    if (transactionId == null || transactionId.trim().isEmpty()) {
      log.warn("Cannot refresh cache - transaction ID is null or empty");
      return;
    }

    try {
      // Evict existing cache
      evictPaymentTransactionCache(transactionId.trim());

      // Fetch fresh data from database
      Optional<PaymentTransaction> freshData = paymentTransactionRepository.findById(transactionId.trim());
      if (freshData != null) {
        // Manually put fresh data into cache
        Cache cache = cacheManager.getCache("paymentTransactionCache");
        if (cache != null) {
          cache.put(transactionId, freshData);
          log.info("Force refreshed cache for transaction ID: {} with fresh data", transactionId);
        }
      } else {
        log.warn("No fresh data available for transaction ID: {}", transactionId);
      }
    } catch (Exception e) {
      log.error("Failed to force refresh cache for transaction ID: {}. Error: {}", transactionId, e.getMessage(), e);
    }
  }

  /**
   * Force refresh transaction cache by customer ID
   */
  public void forceRefreshTransactionsByCustomerId(Integer customerId) {
    if (customerId == null) {
      log.warn("Cannot refresh cache - customer ID is null");
      return;
    }

    try {
      // Evict existing caches for this customer
      evictCustomerTransactionCaches(customerId);
      evictTransactionsListCache(); // Also evict list cache as it may contain this customer's data

      log.info("Force refreshed transaction caches for customer ID: {}", customerId);
    } catch (Exception e) {
      log.error("Failed to force refresh transaction caches for customer ID: {}. Error: {}", customerId, e.getMessage(),
          e);
    }
  }
}
