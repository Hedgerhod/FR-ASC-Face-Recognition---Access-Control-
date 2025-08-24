package vn.edu.fpt.fracs.loadbalancer;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Tracker để theo dõi thống kê của các service instances
 * Bao gồm: error rate, số request đang xử lý, response time, circuit breaker
 * state
 */
public class InstanceStatsTracker {

    private static final Logger log = LoggerFactory.getLogger(InstanceStatsTracker.class);

    // Map lưu trữ stats cho từng instance
    private final ConcurrentHashMap<String, InstanceStats> instanceStatsMap = new ConcurrentHashMap<>();

    // Cấu hình circuit breaker
    private static final int ERROR_THRESHOLD = 5; // Số lỗi liên tiếp để mở circuit
    private static final long CIRCUIT_OPEN_DURATION_MS = 30000; // 30 giây
    private static final int MIN_REQUESTS_FOR_CIRCUIT_EVALUATION = 3;

    /**
     * Ghi nhận một request mới cho instance
     */
    public void recordRequest(String instanceKey) {
        InstanceStats stats = getStats(instanceKey);
        stats.incrementActiveRequests();
        stats.incrementTotalConnections();
        log.debug("Recorded request for instance: {}, active requests: {}",
                instanceKey, stats.getActiveRequests());
    }

    /**
     * Ghi nhận request thành công
     */
    public void recordSuccess(String instanceKey) {
        InstanceStats stats = getStats(instanceKey);
        stats.decrementActiveRequests();
        stats.recordSuccess();

        // Reset circuit breaker nếu cần
        if (stats.isCircuitBreakerOpen() && stats.shouldTryReset()) {
            stats.resetCircuitBreaker();
            log.info("Circuit breaker reset for instance: {}", instanceKey);
        }

        log.debug("Recorded success for instance: {}, active requests: {}, success rate: {}",
                instanceKey, stats.getActiveRequests(), stats.getSuccessRate());
    }

    /**
     * Ghi nhận lỗi
     */
    public void recordError(String instanceKey) {
        InstanceStats stats = getStats(instanceKey);
        stats.decrementActiveRequests();
        stats.recordError();

        // Kiểm tra circuit breaker
        if (stats.shouldOpenCircuit()) {
            stats.openCircuitBreaker();
            log.warn("Circuit breaker opened for instance: {} after {} consecutive errors",
                    instanceKey, stats.getConsecutiveErrors());
        }

        log.debug("Recorded error for instance: {}, active requests: {}, error rate: {}",
                instanceKey, stats.getActiveRequests(), stats.getErrorRate());
    }

    /**
     * Ghi nhận response time
     */
    public void recordResponseTime(String instanceKey, long responseTimeMs) {
        InstanceStats stats = getStats(instanceKey);
        stats.addResponseTime(responseTimeMs);
        log.debug("Recorded response time for instance: {}, time: {}ms, average: {}ms",
                instanceKey, responseTimeMs, stats.getAverageResponseTime());
    }

    /**
     * Lấy stats cho instance, tạo mới nếu chưa có
     */
    public InstanceStats getStats(String instanceKey) {
        return instanceStatsMap.computeIfAbsent(instanceKey, k -> new InstanceStats());
    }

    /**
     * Dọn dẹp stats cũ (có thể gọi định kỳ)
     */
    public void cleanup() {
        Instant cutoff = Instant.now().minus(1, ChronoUnit.HOURS);
        instanceStatsMap.entrySet().removeIf(entry -> {
            InstanceStats stats = entry.getValue();
            return stats.getLastAccessTime().isBefore(cutoff) && stats.getActiveRequests() == 0;
        });
        log.debug("Cleaned up old instance stats, remaining instances: {}", instanceStatsMap.size());
    }

    /**
     * Lấy tổng số instances đang theo dõi
     */
    public int getTrackedInstanceCount() {
        return instanceStatsMap.size();
    }
}

/**
 * Class lưu trữ thống kê cho một instance
 */
class InstanceStats {

    // Counters
    private final AtomicInteger activeRequests = new AtomicInteger(0);
    private final AtomicLong totalRequests = new AtomicLong(0);
    private final AtomicLong totalErrors = new AtomicLong(0);
    private final AtomicLong totalConnections = new AtomicLong(0);

    // Response time tracking
    private final AtomicLong totalResponseTime = new AtomicLong(0);
    private final AtomicLong responseTimeCount = new AtomicLong(0);

    // Circuit breaker state
    private volatile boolean circuitBreakerOpen = false;
    private volatile Instant circuitOpenTime = null;
    private final AtomicInteger consecutiveErrors = new AtomicInteger(0);

    // Timestamps
    private volatile Instant lastAccessTime = Instant.now();
    private volatile Instant lastErrorTime = null;

    // Constants
    private static final int ERROR_THRESHOLD = 5;
    private static final long CIRCUIT_OPEN_DURATION_MS = 30000; // 30 seconds
    private static final int MIN_REQUESTS_FOR_CIRCUIT_EVALUATION = 3;
    private static final long RESPONSE_TIME_WINDOW_MS = 60000; // 1 minute

    /**
     * Tăng số request đang xử lý
     */
    public void incrementActiveRequests() {
        activeRequests.incrementAndGet();
        totalRequests.incrementAndGet();
        updateLastAccessTime();
    }

    /**
     * Giảm số request đang xử lý
     */
    public void decrementActiveRequests() {
        activeRequests.decrementAndGet();
    }

    /**
     * Tăng số connection tổng
     */
    public void incrementTotalConnections() {
        totalConnections.incrementAndGet();
    }

    /**
     * Ghi nhận thành công
     */
    public void recordSuccess() {
        consecutiveErrors.set(0);
        updateLastAccessTime();
    }

    /**
     * Ghi nhận lỗi
     */
    public void recordError() {
        totalErrors.incrementAndGet();
        consecutiveErrors.incrementAndGet();
        lastErrorTime = Instant.now();
        updateLastAccessTime();
    }

    /**
     * Thêm response time
     */
    public void addResponseTime(long responseTimeMs) {
        totalResponseTime.addAndGet(responseTimeMs);
        responseTimeCount.incrementAndGet();
        updateLastAccessTime();
    }

    /**
     * Mở circuit breaker
     */
    public void openCircuitBreaker() {
        circuitBreakerOpen = true;
        circuitOpenTime = Instant.now();
    }

    /**
     * Reset circuit breaker
     */
    public void resetCircuitBreaker() {
        circuitBreakerOpen = false;
        circuitOpenTime = null;
        consecutiveErrors.set(0);
    }

    /**
     * Cập nhật thời gian truy cập cuối
     */
    private void updateLastAccessTime() {
        lastAccessTime = Instant.now();
    }

    // Getters

    public int getActiveRequests() {
        return activeRequests.get();
    }

    public long getTotalRequests() {
        return totalRequests.get();
    }

    public long getTotalErrors() {
        return totalErrors.get();
    }

    public long getTotalConnections() {
        return totalConnections.get();
    }

    public int getConsecutiveErrors() {
        return consecutiveErrors.get();
    }

    public boolean isCircuitBreakerOpen() {
        // Kiểm tra xem circuit có cần tự động đóng không
        if (circuitBreakerOpen && circuitOpenTime != null) {
            long timeSinceOpen = Instant.now().toEpochMilli() - circuitOpenTime.toEpochMilli();
            if (timeSinceOpen >= CIRCUIT_OPEN_DURATION_MS) {
                // Chuyển sang half-open state
                return false;
            }
        }
        return circuitBreakerOpen;
    }

    public Instant getLastAccessTime() {
        return lastAccessTime;
    }

    /**
     * Tính error rate (tỷ lệ lỗi)
     */
    public double getErrorRate() {
        long total = totalRequests.get();
        if (total == 0) {
            return 0.0;
        }
        return (double) totalErrors.get() / total;
    }

    /**
     * Tính success rate (tỷ lệ thành công)
     */
    public double getSuccessRate() {
        return 1.0 - getErrorRate();
    }

    /**
     * Tính average response time
     */
    public double getAverageResponseTime() {
        long count = responseTimeCount.get();
        if (count == 0) {
            return 0.0;
        }
        return (double) totalResponseTime.get() / count;
    }

    /**
     * Kiểm tra có nên mở circuit breaker không
     */
    public boolean shouldOpenCircuit() {
        return !circuitBreakerOpen &&
                consecutiveErrors.get() >= ERROR_THRESHOLD &&
                totalRequests.get() >= MIN_REQUESTS_FOR_CIRCUIT_EVALUATION;
    }

    /**
     * Kiểm tra có nên thử reset circuit breaker không
     */
    public boolean shouldTryReset() {
        if (!circuitBreakerOpen) {
            return false;
        }

        if (circuitOpenTime == null) {
            return true;
        }

        long timeSinceOpen = Instant.now().toEpochMilli() - circuitOpenTime.toEpochMilli();
        return timeSinceOpen >= CIRCUIT_OPEN_DURATION_MS;
    }

    /**
     * Kiểm tra instance có healthy không
     */
    public boolean isHealthy() {
        return !isCircuitBreakerOpen() &&
                getErrorRate() < 0.5 && // Error rate < 50%
                getActiveRequests() < 100; // Không quá tải
    }
}
