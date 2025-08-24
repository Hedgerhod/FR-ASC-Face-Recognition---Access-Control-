package com.fracs.user_service.services;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.fracs.user_service.configs.CircuitBreakerConfig;

import lombok.extern.slf4j.Slf4j;

/**
 * Circuit Breaker Service for protecting critical operations
 * Provides failsafe mechanisms without external dependencies
 */
@Service
@Slf4j
public class CircuitBreakerService {

  private final CircuitBreakerConfig databaseCircuitBreaker;
  private final CircuitBreakerConfig auditLogCircuitBreaker;
  private final CircuitBreakerConfig externalServiceCircuitBreaker;
  private final CircuitBreakerConfig cacheCircuitBreaker;

  @Autowired
  @Qualifier("auditLogExecutor")
  private Executor auditLogExecutor;

  @Autowired
  @Qualifier("externalServiceExecutor")
  private Executor externalServiceExecutor;

  @Autowired
  @Qualifier("cacheExecutor")
  private Executor cacheExecutor;

  public CircuitBreakerService(
      @Qualifier("databaseCircuitBreaker") CircuitBreakerConfig databaseCircuitBreaker,
      @Qualifier("auditLogCircuitBreaker") CircuitBreakerConfig auditLogCircuitBreaker,
      @Qualifier("externalServiceCircuitBreaker") CircuitBreakerConfig externalServiceCircuitBreaker,
      @Qualifier("cacheCircuitBreaker") CircuitBreakerConfig cacheCircuitBreaker) {
    this.databaseCircuitBreaker = databaseCircuitBreaker;
    this.auditLogCircuitBreaker = auditLogCircuitBreaker;
    this.externalServiceCircuitBreaker = externalServiceCircuitBreaker;
    this.cacheCircuitBreaker = cacheCircuitBreaker;
  }

  /**
   * Execute database operation with Circuit Breaker protection
   */
  public <T> T executeDatabase(Supplier<T> operation, Supplier<T> fallback) {
    return executeWithCircuitBreaker(databaseCircuitBreaker, operation, fallback);
  }

  /**
   * Execute database operation with Circuit Breaker protection (void operations)
   */
  public void executeDatabaseVoid(Runnable operation, Runnable fallback) {
    executeWithCircuitBreakerVoid(databaseCircuitBreaker, operation, fallback);
  }

  /**
   * Execute external service operation with Circuit Breaker protection
   */
  public <T> T executeExternalService(Supplier<T> operation, Supplier<T> fallback) {
    return executeWithCircuitBreaker(externalServiceCircuitBreaker, operation, fallback);
  }

  /**
   * Execute external service operation with Circuit Breaker protection (void
   * operations)
   */
  public void executeExternalServiceVoid(Runnable operation, Runnable fallback) {
    executeWithCircuitBreakerVoid(externalServiceCircuitBreaker, operation, fallback);
  }

  /**
   * Execute cache operation with Circuit Breaker protection
   */
  public <T> T executeCache(Supplier<T> operation, Supplier<T> fallback) {
    return executeWithCircuitBreaker(cacheCircuitBreaker, operation, fallback);
  }

  /**
   * Execute cache operation with Circuit Breaker protection (void operations)
   */
  public void executeCacheVoid(Runnable operation, Runnable fallback) {
    executeWithCircuitBreakerVoid(cacheCircuitBreaker, operation, fallback);
  }

  /**
   * Execute audit log operation asynchronously with Circuit Breaker protection
   * This prevents audit logging from blocking main operations
   */
  @Async("auditLogExecutor")
  public CompletableFuture<Void> executeAuditLogAsync(Runnable operation) {
    return CompletableFuture.runAsync(() -> {
      if (!auditLogCircuitBreaker.isCallPermitted()) {
        log.warn("Audit log Circuit Breaker OPEN - skipping audit log to protect system");
        return;
      }

      try {
        operation.run();
        auditLogCircuitBreaker.recordSuccess();
      } catch (Exception e) {
        auditLogCircuitBreaker.recordFailure();
        log.warn("Audit log operation failed: {}", e.getMessage());
        // Don't throw exception - audit logging should not fail main operations
      }
    }, auditLogExecutor);
  }

  /**
   * Execute audit log operation synchronously with Circuit Breaker protection
   * Use this when audit logging result is needed immediately
   */
  public void executeAuditLog(Runnable operation) {
    if (!auditLogCircuitBreaker.isCallPermitted()) {
      log.warn("Audit log Circuit Breaker OPEN - skipping audit log to protect system");
      return;
    }

    try {
      operation.run();
      auditLogCircuitBreaker.recordSuccess();
    } catch (Exception e) {
      auditLogCircuitBreaker.recordFailure();
      log.warn("Audit log operation failed: {}", e.getMessage());
      // Don't throw exception - audit logging should not fail main operations
    }
  }

  /**
   * Generic Circuit Breaker execution with fallback
   */
  private <T> T executeWithCircuitBreaker(CircuitBreakerConfig circuitBreaker,
                                          Supplier<T> operation,
                                          Supplier<T> fallback) {
    if (!circuitBreaker.isCallPermitted()) {
      log.warn("{} Circuit Breaker OPEN - using fallback", circuitBreaker.getName());
      return fallback.get();
    }

    try {
      T result = operation.get();
      circuitBreaker.recordSuccess();
      return result;
    } catch (Exception e) {
      circuitBreaker.recordFailure();
      log.error("{} operation failed: {}", circuitBreaker.getName(), e.getMessage());

      // Use fallback on failure
      try {
        return fallback.get();
      } catch (Exception fallbackException) {
        log.error("{} fallback also failed: {}", circuitBreaker.getName(), fallbackException.getMessage());
        throw new RuntimeException("Both primary and fallback operations failed for " + circuitBreaker.getName(), e);
      }
    }
  }

  /**
   * Generic Circuit Breaker execution with fallback for void operations
   */
  private void executeWithCircuitBreakerVoid(CircuitBreakerConfig circuitBreaker,
                                             Runnable operation,
                                             Runnable fallback) {
    if (!circuitBreaker.isCallPermitted()) {
      log.warn("{} Circuit Breaker OPEN - using fallback", circuitBreaker.getName());
      fallback.run();
      return;
    }

    try {
      operation.run();
      circuitBreaker.recordSuccess();
    } catch (Exception e) {
      circuitBreaker.recordFailure();
      log.error("{} operation failed: {}", circuitBreaker.getName(), e.getMessage());

      // Use fallback on failure
      try {
        fallback.run();
      } catch (Exception fallbackException) {
        log.error("{} fallback also failed: {}", circuitBreaker.getName(), fallbackException.getMessage());
        throw new RuntimeException("Both primary and fallback operations failed for " + circuitBreaker.getName(), e);
      }
    }
  }

  /**
   * Get Circuit Breaker status for monitoring
   */
  public String getCircuitBreakerStatus() {
    return String.format(
        "Circuit Breaker Status: Database[%s %.1f%%], AuditLog[%s %.1f%%], ExtService[%s %.1f%%], Cache[%s %.1f%%]",
        databaseCircuitBreaker.getState(), databaseCircuitBreaker.getCurrentFailureRate(),
        auditLogCircuitBreaker.getState(), auditLogCircuitBreaker.getCurrentFailureRate(),
        externalServiceCircuitBreaker.getState(), externalServiceCircuitBreaker.getCurrentFailureRate(),
        cacheCircuitBreaker.getState(), cacheCircuitBreaker.getCurrentFailureRate());
  }

  /**
   * Reset all Circuit Breakers (for admin operations)
   */
  public void resetAllCircuitBreakers() {
    databaseCircuitBreaker.reset();
    auditLogCircuitBreaker.reset();
    externalServiceCircuitBreaker.reset();
    cacheCircuitBreaker.reset();
    log.info("All Circuit Breakers have been reset");
  }

  /**
   * Reset specific Circuit Breaker
   */
  public void resetCircuitBreaker(String name) {
    switch (name.toLowerCase()) {
      case "database":
        databaseCircuitBreaker.reset();
        break;
      case "audit-log":
        auditLogCircuitBreaker.reset();
        break;
      case "external-service":
        externalServiceCircuitBreaker.reset();
        break;
      case "cache":
        cacheCircuitBreaker.reset();
        break;
      default:
        log.warn("Unknown circuit breaker name: {}", name);
        return;
    }
    log.info("Circuit Breaker '{}' has been reset", name);
  }
}
