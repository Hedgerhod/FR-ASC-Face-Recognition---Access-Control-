package vn.edu.fpt.fracs.config;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClients;
import org.springframework.cloud.loadbalancer.core.ReactorLoadBalancer;
import org.springframework.cloud.loadbalancer.core.RoundRobinLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * Service-specific Load Balancer Configuration
 * Cấu hình Load Balancer riêng biệt cho từng service
 */
@Configuration
@LoadBalancerClients({
        @LoadBalancerClient(name = "user-service", configuration = ServiceLoadBalancerConfiguration.UserServiceConfiguration.class),
        @LoadBalancerClient(name = "access-management-service", configuration = ServiceLoadBalancerConfiguration.AccessManagementServiceConfiguration.class),
        @LoadBalancerClient(name = "access-control-service", configuration = ServiceLoadBalancerConfiguration.AccessControlServiceConfiguration.class),
        @LoadBalancerClient(name = "package-service", configuration = ServiceLoadBalancerConfiguration.PackageServiceConfiguration.class),
        @LoadBalancerClient(name = "payment-service", configuration = ServiceLoadBalancerConfiguration.PaymentServiceConfiguration.class),
        @LoadBalancerClient(name = "controlpoint-service", configuration = ServiceLoadBalancerConfiguration.ControlPointServiceConfiguration.class),
        @LoadBalancerClient(name = "notification-service", configuration = ServiceLoadBalancerConfiguration.NotificationServiceConfiguration.class)
})
public class ServiceLoadBalancerConfiguration {

    /**
     * Configuration cho User Service
     */
    @Configuration
    static class UserServiceConfiguration {
        @Bean
        public ReactorLoadBalancer<ServiceInstance> userServiceLoadBalancer(
                Environment environment,
                LoadBalancerClientFactory loadBalancerClientFactory) {

            String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
            return new RoundRobinLoadBalancer(
                    loadBalancerClientFactory.getLazyProvider(name, ServiceInstanceListSupplier.class),
                    name);
        }
    }

    /**
     * Configuration cho Access Management Service
     */
    @Configuration
    static class AccessManagementServiceConfiguration {
        @Bean
        public ReactorLoadBalancer<ServiceInstance> accessManagementServiceLoadBalancer(
                Environment environment,
                LoadBalancerClientFactory loadBalancerClientFactory) {

            String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
            return new RoundRobinLoadBalancer(
                    loadBalancerClientFactory.getLazyProvider(name, ServiceInstanceListSupplier.class),
                    name);
        }
    }

    /**
     * Configuration cho Access Control Service
     */
    @Configuration
    static class AccessControlServiceConfiguration {
        @Bean
        public ReactorLoadBalancer<ServiceInstance> accessControlServiceLoadBalancer(
                Environment environment,
                LoadBalancerClientFactory loadBalancerClientFactory) {

            String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
            return new RoundRobinLoadBalancer(
                    loadBalancerClientFactory.getLazyProvider(name, ServiceInstanceListSupplier.class),
                    name);
        }
    }

    /**
     * Configuration cho Package Service
     */
    @Configuration
    static class PackageServiceConfiguration {
        @Bean
        public ReactorLoadBalancer<ServiceInstance> packageServiceLoadBalancer(
                Environment environment,
                LoadBalancerClientFactory loadBalancerClientFactory) {

            String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
            return new RoundRobinLoadBalancer(
                    loadBalancerClientFactory.getLazyProvider(name, ServiceInstanceListSupplier.class),
                    name);
        }
    }

    /**
     * Configuration cho Payment Service
     */
    @Configuration
    static class PaymentServiceConfiguration {
        @Bean
        public ReactorLoadBalancer<ServiceInstance> paymentServiceLoadBalancer(
                Environment environment,
                LoadBalancerClientFactory loadBalancerClientFactory) {

            String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
            return new RoundRobinLoadBalancer(
                    loadBalancerClientFactory.getLazyProvider(name, ServiceInstanceListSupplier.class),
                    name);
        }
    }

    /**
     * Configuration cho Control Point Service
     */
    @Configuration
    static class ControlPointServiceConfiguration {
        @Bean
        public ReactorLoadBalancer<ServiceInstance> controlPointServiceLoadBalancer(
                Environment environment,
                LoadBalancerClientFactory loadBalancerClientFactory) {

            String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
            return new RoundRobinLoadBalancer(
                    loadBalancerClientFactory.getLazyProvider(name, ServiceInstanceListSupplier.class),
                    name);
        }
    }

    /**
     * Configuration cho Notification Service
     */
    @Configuration
    static class NotificationServiceConfiguration {
        @Bean
        public ReactorLoadBalancer<ServiceInstance> notificationServiceLoadBalancer(
                Environment environment,
                LoadBalancerClientFactory loadBalancerClientFactory) {

            String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
            return new RoundRobinLoadBalancer(
                    loadBalancerClientFactory.getLazyProvider(name, ServiceInstanceListSupplier.class),
                    name);
        }
    }
}
