package vn.edu.fpt.fracs.loadbalancer;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.CompletionContext;
import org.springframework.cloud.client.loadbalancer.LoadBalancerLifecycle;
import org.springframework.cloud.client.loadbalancer.Request;
import org.springframework.cloud.client.loadbalancer.Response;
import org.springframework.stereotype.Component;

/**
 * Lifecycle component để theo dõi và cập nhật thống kê cho
 * BestAvailableLoadBalancer
 */
@Component
public class BestAvailableLoadBalancerLifecycle implements LoadBalancerLifecycle<Object, Object, ServiceInstance> {

    private static final Logger log = LoggerFactory.getLogger(BestAvailableLoadBalancerLifecycle.class);

    // Shared stats tracker instance
    private static final InstanceStatsTracker STATS_TRACKER = new InstanceStatsTracker();

    // Theo dõi thời gian bắt đầu request
    private final ConcurrentHashMap<String, Instant> requestStartTimes = new ConcurrentHashMap<>();

    /**
     * Gọi khi bắt đầu load balancing
     */
    @Override
    public void onStart(Request<Object> request) {
        // Ghi nhận thời gian bắt đầu request để tính response time
        String requestId = generateRequestId(request);
        requestStartTimes.put(requestId, Instant.now());

        log.debug("Load balancer request started: {}", requestId);
    }

    /**
     * Gọi khi có response từ load balancer
     */
    @Override
    public void onStartRequest(Request<Object> request, Response<ServiceInstance> lbResponse) {
        if (lbResponse.hasServer()) {
            ServiceInstance instance = lbResponse.getServer();
            String instanceKey = getInstanceKey(instance);

            // Ghi nhận request cho instance
            STATS_TRACKER.recordRequest(instanceKey);

            log.debug("Request routed to instance: {}", instanceKey);
        }
    }

    /**
     * Gọi khi request hoàn thành
     */
    @Override
    public void onComplete(CompletionContext<Object, ServiceInstance, Object> completionContext) {
        // Lấy service instance từ completion context
        Response<ServiceInstance> lbResponse = completionContext.getLoadBalancerResponse();
        if (lbResponse == null || !lbResponse.hasServer()) {
            return;
        }

        ServiceInstance instance = lbResponse.getServer();
        String instanceKey = getInstanceKey(instance);

        // Tạo request ID để tracking (sử dụng instance key làm fallback)
        String requestId = instanceKey + "-" + System.currentTimeMillis();

        // Tính response time
        Instant startTime = requestStartTimes.remove(requestId);
        if (startTime != null) {
            long responseTime = Instant.now().toEpochMilli() - startTime.toEpochMilli();
            STATS_TRACKER.recordResponseTime(instanceKey, responseTime);
        }

        // Ghi nhận kết quả request
        Throwable throwable = completionContext.getThrowable();
        if (throwable != null) {
            STATS_TRACKER.recordError(instanceKey);
            log.debug("Request failed for instance: {}, error: {}", instanceKey, throwable.getMessage());
        } else {
            STATS_TRACKER.recordSuccess(instanceKey);
            log.debug("Request completed successfully for instance: {}", instanceKey);
        }
    }

    /**
     * Lấy instance key duy nhất
     */
    private String getInstanceKey(ServiceInstance instance) {
        return instance.getHost() + ":" + instance.getPort();
    }

    /**
     * Tạo request ID duy nhất để tracking
     */
    private String generateRequestId(Request<?> request) {
        // Sử dụng hashCode và timestamp làm request ID
        return request.hashCode() + "-" + System.currentTimeMillis();
    }

    /**
     * Lấy shared stats tracker instance
     */
    public static InstanceStatsTracker getStatsTracker() {
        return STATS_TRACKER;
    }

    /**
     * Kiểm tra class có hỗ trợ cho load balancer type này không
     */
    @Override
    @SuppressWarnings("rawtypes")
    public boolean supports(Class requestContextClass, Class responseClass, Class serverTypeClass) {
        return ServiceInstance.class.isAssignableFrom(serverTypeClass);
    }
}
