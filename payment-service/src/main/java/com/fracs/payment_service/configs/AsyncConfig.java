package com.fracs.payment_service.configs;

import java.util.concurrent.Executor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 🚀 Async Configuration for Payment Service
 * 
 * Optimized for high-performance payment processing with multiple thread pools
 * for different types of operations to prevent blocking.
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * Primary task executor for payment processing operations
     * High-priority pool for payment creation and processing
     * 
     * @return configured ThreadPoolTaskExecutor for payments
     */
    @Bean(name = "paymentTaskExecutor")
    public Executor paymentTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Optimized for payment processing - high throughput
        executor.setCorePoolSize(8); // Keep 8 threads alive
        executor.setMaxPoolSize(20); // Scale up to 20 threads under load
        executor.setQueueCapacity(1000); // Large queue for payment requests
        executor.setThreadNamePrefix("Payment-");
        executor.setKeepAliveSeconds(180); // Keep threads alive longer for payment processing
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(120); // Wait longer for payment completion

        // Handle thread pool exhaustion gracefully
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());

        executor.initialize();
        return executor;
    }

    /**
     * Secondary task executor for non-critical operations
     * Lower priority pool for invoice creation, notifications, etc.
     * 
     * @return configured ThreadPoolTaskExecutor for background tasks
     */
    @Bean(name = "backgroundTaskExecutor")
    public Executor backgroundTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Smaller pool for background operations
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("Background-");
        executor.setKeepAliveSeconds(60);
        executor.setWaitForTasksToCompleteOnShutdown(false); // Don't wait for background tasks
        executor.setAwaitTerminationSeconds(30);

        executor.initialize();
        return executor;
    }

    /**
     * High-performance executor for validation operations
     * Fast, lightweight pool for validation caching and quick operations
     * 
     * @return configured ThreadPoolTaskExecutor for validation
     */
    @Bean(name = "validationTaskExecutor")
    public Executor validationTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Fast, lightweight pool
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(12);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("Validation-");
        executor.setKeepAliveSeconds(30);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(15);

        executor.initialize();
        return executor;
    }
}
