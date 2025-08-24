package com.fracs.user_service.configs;

import java.time.Duration;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for Circuit Breaker beans and executors
 */
@Configuration
public class CircuitBreakerBeanConfig {

  /**
   * Database Circuit Breaker configuration
   * Higher reliability requirements - lower threshold, longer wait time
   */
  @Bean
  @Qualifier("databaseCircuitBreaker")
  public CircuitBreakerConfig databaseCircuitBreaker() {
    return new CircuitBreakerConfig(
        "Database",
        5, // minimum number of calls
        60.0f, // failure rate threshold (60%)
        Duration.ofSeconds(30) // wait duration in open state
    );
  }

  /**
   * Audit Log Circuit Breaker configuration
   * More lenient - audit logs should not block main operations
   */
  @Bean
  @Qualifier("auditLogCircuitBreaker")
  public CircuitBreakerConfig auditLogCircuitBreaker() {
    return new CircuitBreakerConfig(
        "AuditLog",
        10, // minimum number of calls
        80.0f, // failure rate threshold (80%)
        Duration.ofSeconds(15) // wait duration in open state
    );
  }

  /**
   * External Service Circuit Breaker configuration
   * Standard configuration for external service calls
   */
  @Bean
  @Qualifier("externalServiceCircuitBreaker")
  public CircuitBreakerConfig externalServiceCircuitBreaker() {
    return new CircuitBreakerConfig(
        "ExternalService",
        8, // minimum number of calls
        70.0f, // failure rate threshold (70%)
        Duration.ofSeconds(20) // wait duration in open state
    );
  }

  /**
   * Cache Circuit Breaker configuration
   * More lenient - cache failures should fallback to direct data access
   */
  @Bean
  @Qualifier("cacheCircuitBreaker")
  public CircuitBreakerConfig cacheCircuitBreaker() {
    return new CircuitBreakerConfig(
        "Cache",
        10, // minimum number of calls
        90.0f, // failure rate threshold (90%)
        Duration.ofSeconds(10) // wait duration in open state
    );
  }

  /**
   * Executor for audit log operations
   * Separate thread pool to prevent blocking main operations
   */
  @Bean
  @Qualifier("auditLogExecutor")
  public Executor auditLogExecutor() {
    return Executors.newFixedThreadPool(2);
  }

  /**
   * Executor for external service operations
   * Separate thread pool for external service calls
   */
  @Bean
  @Qualifier("externalServiceExecutor")
  public Executor externalServiceExecutor() {
    return Executors.newFixedThreadPool(4);
  }

  /**
   * Executor for cache operations
   * Separate thread pool for cache operations
   */
  @Bean
  @Qualifier("cacheExecutor")
  public Executor cacheExecutor() {
    return Executors.newFixedThreadPool(3);
  }
}
