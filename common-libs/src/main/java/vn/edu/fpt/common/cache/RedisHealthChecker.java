package vn.edu.fpt.common.cache;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * Redis Health Checker with Circuit Breaker pattern
 * Monitors Redis availability and provides circuit breaker functionality
 */
@Component
@Slf4j
public class RedisHealthChecker {

    private final RedisTemplate<String, Object> redisTemplate;

    // Circuit breaker state
    private final AtomicBoolean isRedisAvailable = new AtomicBoolean(true);
    private final AtomicInteger consecutiveFailures = new AtomicInteger(0);

    // Configuration
    private static final int FAILURE_THRESHOLD = 3;
    private static final String HEALTH_CHECK_KEY = "health_check";
    private static final String HEALTH_CHECK_VALUE = "ping";

    public RedisHealthChecker(@Qualifier("cacheRedisTemplate") RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Check if Redis is currently available
     * 
     * @return true if Redis is available, false otherwise
     */
    public boolean isRedisAvailable() {
        return isRedisAvailable.get();
    }

    /**
     * Record a Redis operation failure
     * This will increment the failure counter and potentially mark Redis as
     * unavailable
     */
    public void recordFailure() {
        int failures = consecutiveFailures.incrementAndGet();
        log.debug("Redis failure recorded. Consecutive failures: {}", failures);

        if (failures >= FAILURE_THRESHOLD) {
            if (isRedisAvailable.compareAndSet(true, false)) {
                log.warn("Redis marked as UNAVAILABLE after {} consecutive failures", failures);
            }
        }
    }

    /**
     * Record a successful Redis operation
     * This will reset the failure counter and mark Redis as available
     */
    public void recordSuccess() {
        if (consecutiveFailures.get() > 0) {
            consecutiveFailures.set(0);
            log.debug("Redis failure counter reset");
        }

        if (isRedisAvailable.compareAndSet(false, true)) {
            log.info("Redis marked as AVAILABLE again");
        }
    }

    /**
     * Perform active health check on Redis
     * This method is called periodically to verify Redis connectivity
     */
    @Scheduled(fixedDelay = 30000) // Check every 30 seconds
    public void performHealthCheck() {
        try {
            // Simple ping operation
            redisTemplate.opsForValue().set(HEALTH_CHECK_KEY, HEALTH_CHECK_VALUE, 10,
                    java.util.concurrent.TimeUnit.SECONDS);
            String result = (String) redisTemplate.opsForValue().get(HEALTH_CHECK_KEY);

            if (HEALTH_CHECK_VALUE.equals(result)) {
                recordSuccess();
                log.debug("Redis health check PASSED");
            } else {
                recordFailure();
                log.warn("Redis health check FAILED - unexpected response: {}", result);
            }

        } catch (Exception e) {
            recordFailure();
            log.warn("Redis health check FAILED - exception: {}", e.getMessage());
        }
    }

    /**
     * Manual health check - can be called on-demand
     * 
     * @return true if Redis is responding to ping, false otherwise
     */
    public boolean checkRedisHealth() {
        try {
            redisTemplate.opsForValue().set(HEALTH_CHECK_KEY, HEALTH_CHECK_VALUE, 10,
                    java.util.concurrent.TimeUnit.SECONDS);
            String result = (String) redisTemplate.opsForValue().get(HEALTH_CHECK_KEY);

            boolean isHealthy = HEALTH_CHECK_VALUE.equals(result);
            if (isHealthy) {
                recordSuccess();
            } else {
                recordFailure();
            }

            return isHealthy;

        } catch (Exception e) {
            recordFailure();
            log.debug("Manual Redis health check failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Get current failure count
     * 
     * @return number of consecutive failures
     */
    public int getConsecutiveFailures() {
        return consecutiveFailures.get();
    }

    /**
     * Reset the circuit breaker state
     * This method can be used to manually reset the state when Redis is fixed
     */
    public void reset() {
        consecutiveFailures.set(0);
        isRedisAvailable.set(true);
        log.info("Redis health checker state has been reset");
    }

    /**
     * Get detailed health status
     * 
     * @return health status information
     */
    public HealthStatus getHealthStatus() {
        return HealthStatus.builder()
                .isAvailable(isRedisAvailable.get())
                .consecutiveFailures(consecutiveFailures.get())
                .failureThreshold(FAILURE_THRESHOLD)
                .build();
    }

    @lombok.Builder
    @lombok.Data
    public static class HealthStatus {
        private boolean isAvailable;
        private int consecutiveFailures;
        private int failureThreshold;
    }
}
