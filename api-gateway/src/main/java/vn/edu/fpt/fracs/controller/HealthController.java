package vn.edu.fpt.fracs.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Health Check và Service Discovery Controller
 * Cung cấp thông tin về trạng thái và các service instances đã đăng ký
 */
@RestController
@RequestMapping("/actuator")
public class HealthController {

    @Autowired
    private DiscoveryClient discoveryClient;

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", System.currentTimeMillis());
        response.put("service", "gateway-service");
        return ResponseEntity.ok(response);
    }

    /**
     * Lấy danh sách tất cả services đã đăng ký
     */
    @GetMapping("/services")
    public ResponseEntity<Map<String, Object>> getServices() {
        Map<String, Object> response = new HashMap<>();
        List<String> services = discoveryClient.getServices();

        Map<String, List<ServiceInstance>> serviceInstances = new HashMap<>();
        for (String service : services) {
            serviceInstances.put(service, discoveryClient.getInstances(service));
        }

        response.put("services", services);
        response.put("instances", serviceInstances);
        response.put("totalServices", services.size());
        response.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(response);
    }

    /**
     * Lấy thông tin chi tiết của một service cụ thể
     */
    @GetMapping("/services/{serviceName}")
    public ResponseEntity<Map<String, Object>> getServiceInstances(@PathVariable String serviceName) {
        Map<String, Object> response = new HashMap<>();
        List<ServiceInstance> instances = discoveryClient.getInstances(serviceName);

        response.put("serviceName", serviceName);
        response.put("instances", instances);
        response.put("instanceCount", instances.size());
        response.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(response);
    }

    /**
     * Load Balancer Health Check
     */
    @GetMapping("/loadbalancer/health")
    public ResponseEntity<Map<String, Object>> loadBalancerHealth() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("loadBalancer", "Spring Cloud LoadBalancer");
        response.put("strategy", "Round Robin");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
}
