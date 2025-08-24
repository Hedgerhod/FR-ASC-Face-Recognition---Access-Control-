package vn.edu.fpt.fracs.loadbalancer;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.Request;
import org.springframework.cloud.client.loadbalancer.Response;
import org.springframework.cloud.loadbalancer.core.ReactorLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Best Available Load Balancer Implementation
 * Chọn instance có ít lỗi nhất và ít tải nhất trong số các instance đang hoạt
 * động
 */
public class BestAvailableLoadBalancer implements ReactorLoadBalancer<ServiceInstance> {

    private static final Logger log = LoggerFactory.getLogger(BestAvailableLoadBalancer.class);

    private final ObjectProvider<ServiceInstanceListSupplier> serviceInstanceListSupplierProvider;
    private final String serviceId;
    private final InstanceStatsTracker statsTracker;

    public BestAvailableLoadBalancer(
            ObjectProvider<ServiceInstanceListSupplier> serviceInstanceListSupplierProvider,
            String serviceId) {
        this.serviceInstanceListSupplierProvider = serviceInstanceListSupplierProvider;
        this.serviceId = serviceId;
        this.statsTracker = new InstanceStatsTracker();
    }

    @Override
    @SuppressWarnings("rawtypes")
    public Mono<Response<ServiceInstance>> choose(Request request) {
        ServiceInstanceListSupplier supplier = serviceInstanceListSupplierProvider
                .getIfAvailable(NoopServiceInstanceListSupplier::new);

        return supplier.get(request)
                .next()
                .map(serviceInstances -> processInstanceSelection(serviceInstances, request));
    }

    @SuppressWarnings("rawtypes")
    private Response<ServiceInstance> processInstanceSelection(List<ServiceInstance> instances, Request request) {
        if (instances.isEmpty()) {
            log.warn("No servers available for service: {}", serviceId);
            return new EmptyResponse();
        }

        // Lọc ra các instance đang hoạt động
        List<ServiceInstance> availableInstances = instances.stream()
                .filter(this::isInstanceAvailable)
                .collect(Collectors.toList());

        if (availableInstances.isEmpty()) {
            log.warn("No available servers for service: {}", serviceId);
            return new EmptyResponse();
        }

        // Chọn instance tốt nhất
        ServiceInstance bestInstance = selectBestInstance(availableInstances);

        if (bestInstance != null) {
            // Cập nhật thống kê
            statsTracker.recordRequest(getInstanceKey(bestInstance));

            log.debug("Selected instance: {} for service: {}", bestInstance.getInstanceId(), serviceId);
            return new DefaultResponse(bestInstance);
        }

        log.warn("Could not select any instance for service: {}", serviceId);
        return new EmptyResponse();
    }

    /**
     * Chọn instance tốt nhất dựa trên thuật toán Best Available
     * Ưu tiên instance có:
     * 1. Ít lỗi nhất
     * 2. Ít tải nhất (số request đang xử lý)
     * 3. Response time thấp nhất
     */
    private ServiceInstance selectBestInstance(List<ServiceInstance> instances) {
        ServiceInstance bestInstance = null;
        double bestScore = Double.MAX_VALUE;

        for (ServiceInstance instance : instances) {
            String instanceKey = getInstanceKey(instance);
            InstanceStats stats = statsTracker.getStats(instanceKey);

            // Tính điểm cho instance (điểm thấp hơn = tốt hơn)
            double score = calculateInstanceScore(stats);

            if (score < bestScore) {
                bestScore = score;
                bestInstance = instance;
            }
        }

        return bestInstance;
    }

    /**
     * Tính điểm cho instance dựa trên các metrics
     * Điểm thấp hơn = instance tốt hơn
     */
    private double calculateInstanceScore(InstanceStats stats) {
        // Trọng số cho các yếu tố
        double errorWeight = 10.0; // Lỗi có trọng số cao nhất
        double loadWeight = 5.0; // Tải hiện tại
        double responseTimeWeight = 2.0; // Response time
        double connectionWeight = 1.0; // Số kết nối

        // Tính điểm dựa trên các metrics
        double errorScore = stats.getErrorRate() * errorWeight;
        double loadScore = stats.getActiveRequests() * loadWeight;
        double responseTimeScore = stats.getAverageResponseTime() * responseTimeWeight;
        double connectionScore = stats.getTotalConnections() * connectionWeight;

        // Điểm tổng
        double totalScore = errorScore + loadScore + responseTimeScore + connectionScore;

        log.debug("Instance score calculation - Error: {}, Load: {}, ResponseTime: {}, Connections: {}, Total: {}",
                errorScore, loadScore, responseTimeScore, connectionScore, totalScore);

        return totalScore;
    }

    /**
     * Kiểm tra instance có đang hoạt động không
     */
    private boolean isInstanceAvailable(ServiceInstance instance) {
        String instanceKey = getInstanceKey(instance);
        InstanceStats stats = statsTracker.getStats(instanceKey);

        // Kiểm tra circuit breaker
        if (stats.isCircuitBreakerOpen()) {
            log.debug("Instance {} circuit breaker is open", instanceKey);
            return false;
        }

        // Kiểm tra error rate
        if (stats.getErrorRate() > 0.5) { // Nếu error rate > 50%
            log.debug("Instance {} has high error rate: {}", instanceKey, stats.getErrorRate());
            return false;
        }

        return true;
    }

    /**
     * Tạo key duy nhất cho instance
     */
    private String getInstanceKey(ServiceInstance instance) {
        return instance.getHost() + ":" + instance.getPort();
    }

    /**
     * Lấy stats tracker để external monitoring
     */
    public InstanceStatsTracker getStatsTracker() {
        return statsTracker;
    }

    // Response implementations
    private static final class EmptyResponse implements Response<ServiceInstance> {
        @Override
        public boolean hasServer() {
            return false;
        }

        @Override
        public ServiceInstance getServer() {
            return null;
        }
    }

    private static final class DefaultResponse implements Response<ServiceInstance> {
        private final ServiceInstance serviceInstance;

        DefaultResponse(ServiceInstance serviceInstance) {
            this.serviceInstance = serviceInstance;
        }

        @Override
        public boolean hasServer() {
            return serviceInstance != null;
        }

        @Override
        public ServiceInstance getServer() {
            return serviceInstance;
        }
    }

    // No-op supplier fallback
    private static final class NoopServiceInstanceListSupplier implements ServiceInstanceListSupplier {
        @Override
        public String getServiceId() {
            return null;
        }

        @Override
        public Flux<List<ServiceInstance>> get() {
            return Flux.just(List.of());
        }

        @Override
        @SuppressWarnings("rawtypes")
        public Flux<List<ServiceInstance>> get(Request request) {
            return Flux.just(List.of());
        }
    }
}
