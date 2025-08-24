package vn.edu.fpt.fracs.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import vn.edu.fpt.fracs.loadbalancer.BestAvailableLoadBalancerLifecycle;
import vn.edu.fpt.fracs.loadbalancer.InstanceStatsTracker;

/**
 * Controller để monitor trạng thái Load Balancer
 */
@RestController
@RequestMapping("/api/loadbalancer")
public class LoadBalancerMonitorController {

    /**
     * Lấy thống kê tổng quan của load balancer
     */
    @GetMapping("/stats")
    public Map<String, Object> getLoadBalancerStats() {
        InstanceStatsTracker statsTracker = BestAvailableLoadBalancerLifecycle.getStatsTracker();

        Map<String, Object> stats = new HashMap<>();
        stats.put("trackedInstances", statsTracker.getTrackedInstanceCount());
        stats.put("timestamp", System.currentTimeMillis());
        stats.put("algorithm", "BestAvailable");
        stats.put("description", "Load balancer chọn instance có ít lỗi nhất và ít tải nhất");

        return stats;
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public Map<String, Object> getLoadBalancerHealth() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("loadBalancerType", "BestAvailable");
        health.put("timestamp", System.currentTimeMillis());

        return health;
    }
}
