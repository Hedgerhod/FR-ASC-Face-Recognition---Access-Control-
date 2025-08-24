package vn.edu.fpt.fracs.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import vn.edu.fpt.fracs.loadbalancer.BestAvailableLoadBalancerLifecycle;
import vn.edu.fpt.fracs.loadbalancer.InstanceStatsTracker;

/**
 * Configuration cho Best Available Load Balancer
 */
@Configuration
@EnableScheduling
@ConfigurationProperties(prefix = "loadbalancer.bestavailable")
public class BestAvailableLoadBalancerConfig {

    // Cấu hình thông số cho load balancer
    private int errorThreshold = 5; // Số lỗi liên tiếp để mở circuit breaker
    private long circuitOpenDurationMs = 30000; // Thời gian circuit breaker mở (ms)
    private int minRequestsForEvaluation = 3; // Số request tối thiểu để đánh giá circuit breaker
    private double maxErrorRate = 0.5; // Error rate tối đa cho phép (50%)
    private int maxActiveRequests = 100; // Số request đồng thời tối đa

    // Trọng số cho việc tính điểm instance
    private double errorWeight = 10.0; // Trọng số lỗi
    private double loadWeight = 5.0; // Trọng số tải
    private double responseTimeWeight = 2.0; // Trọng số response time
    private double connectionWeight = 1.0; // Trọng số connection

    // Thời gian cleanup
    private long cleanupIntervalMs = 300000; // 5 phút

    /**
     * Scheduled task để dọn dẹp stats cũ
     */
    @Scheduled(fixedRateString = "${loadbalancer.bestavailable.cleanup-interval-ms:300000}")
    public void cleanupOldStats() {
        InstanceStatsTracker statsTracker = BestAvailableLoadBalancerLifecycle.getStatsTracker();
        statsTracker.cleanup();
    }

    // Getters and Setters

    public int getErrorThreshold() {
        return errorThreshold;
    }

    public void setErrorThreshold(int errorThreshold) {
        this.errorThreshold = errorThreshold;
    }

    public long getCircuitOpenDurationMs() {
        return circuitOpenDurationMs;
    }

    public void setCircuitOpenDurationMs(long circuitOpenDurationMs) {
        this.circuitOpenDurationMs = circuitOpenDurationMs;
    }

    public int getMinRequestsForEvaluation() {
        return minRequestsForEvaluation;
    }

    public void setMinRequestsForEvaluation(int minRequestsForEvaluation) {
        this.minRequestsForEvaluation = minRequestsForEvaluation;
    }

    public double getMaxErrorRate() {
        return maxErrorRate;
    }

    public void setMaxErrorRate(double maxErrorRate) {
        this.maxErrorRate = maxErrorRate;
    }

    public int getMaxActiveRequests() {
        return maxActiveRequests;
    }

    public void setMaxActiveRequests(int maxActiveRequests) {
        this.maxActiveRequests = maxActiveRequests;
    }

    public double getErrorWeight() {
        return errorWeight;
    }

    public void setErrorWeight(double errorWeight) {
        this.errorWeight = errorWeight;
    }

    public double getLoadWeight() {
        return loadWeight;
    }

    public void setLoadWeight(double loadWeight) {
        this.loadWeight = loadWeight;
    }

    public double getResponseTimeWeight() {
        return responseTimeWeight;
    }

    public void setResponseTimeWeight(double responseTimeWeight) {
        this.responseTimeWeight = responseTimeWeight;
    }

    public double getConnectionWeight() {
        return connectionWeight;
    }

    public void setConnectionWeight(double connectionWeight) {
        this.connectionWeight = connectionWeight;
    }

    public long getCleanupIntervalMs() {
        return cleanupIntervalMs;
    }

    public void setCleanupIntervalMs(long cleanupIntervalMs) {
        this.cleanupIntervalMs = cleanupIntervalMs;
    }
}
