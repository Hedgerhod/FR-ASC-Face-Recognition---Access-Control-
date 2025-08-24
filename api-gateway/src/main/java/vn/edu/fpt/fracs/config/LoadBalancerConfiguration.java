package vn.edu.fpt.fracs.config;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.ReactorLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import vn.edu.fpt.fracs.loadbalancer.BestAvailableLoadBalancer;

/**
 * Spring Cloud LoadBalancer Configuration
 * Cấu hình Load Balancer để phân phối request đến các service instances
 * Sử dụng BestAvailableRule - chọn instance có ít lỗi nhất và ít tải nhất
 */
@Configuration
public class LoadBalancerConfiguration {

    /**
     * Cấu hình Best Available Load Balancer cho tất cả services
     * Thuật toán này sẽ chọn instance dựa trên:
     * - Ít lỗi nhất (error rate thấp)
     * - Ít tải nhất (active requests thấp)
     * - Response time thấp
     * - Circuit breaker state
     * 
     * @param environment               Environment
     * @param loadBalancerClientFactory LoadBalancerClientFactory
     * @return ReactorLoadBalancer
     */
    @Bean
    public ReactorLoadBalancer<ServiceInstance> reactorServiceInstanceLoadBalancer(
            Environment environment,
            LoadBalancerClientFactory loadBalancerClientFactory) {

        String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);

        return new BestAvailableLoadBalancer(
                loadBalancerClientFactory.getLazyProvider(name, ServiceInstanceListSupplier.class),
                name);
    }
}
