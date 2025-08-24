package com.fracs.package_service.configs;

import java.util.concurrent.Executor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Async configuration for package service
 * Enables asynchronous processing for performance optimization
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * Task executor for async operations
     * Optimized for package history logging and other non-critical async tasks
     * 
     * @return configured ThreadPoolTaskExecutor
     */
    @Bean(name = "packageHistoryTaskExecutor")
    public Executor packageHistoryTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Core pool size - number of threads to keep alive
        executor.setCorePoolSize(2);

        // Maximum pool size - maximum number of threads
        executor.setMaxPoolSize(5);

        // Queue capacity - number of tasks to queue before creating new threads
        executor.setQueueCapacity(100);

        // Thread name prefix for easier debugging
        executor.setThreadNamePrefix("PackageHistory-");

        // Keep alive time for excess threads (in seconds)
        executor.setKeepAliveSeconds(60);

        // Wait for tasks to complete on shutdown
        executor.setWaitForTasksToCompleteOnShutdown(true);

        // Maximum time to wait for tasks to complete on shutdown (in seconds)
        executor.setAwaitTerminationSeconds(30);

        // Initialize the executor
        executor.initialize();

        return executor;
    }

    /**
     * General purpose task executor for other async operations
     * 
     * @return configured ThreadPoolTaskExecutor
     */
    @Bean(name = "generalTaskExecutor")
    public Executor generalTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("General-");
        executor.setKeepAliveSeconds(60);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);

        executor.initialize();

        return executor;
    }

    /**
     * Dedicated executor for face scan status updates
     * Optimized for fast, non-blocking status updates when scan limits are reached
     * 
     * @return configured ThreadPoolTaskExecutor for face scan status updates
     */
    @Bean(name = "faceScanStatusUpdateExecutor")
    public Executor faceScanStatusUpdateExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Optimized for fast status updates
        executor.setCorePoolSize(2); // Small core pool for efficiency
        executor.setMaxPoolSize(5); // Max pool size for burst handling
        executor.setQueueCapacity(100); // Queue capacity for pending tasks
        executor.setThreadNamePrefix("FaceScanStatusUpdate-");
        executor.setKeepAliveSeconds(60); // Keep threads alive for 60 seconds

        // Reject policy: Caller runs (fallback to synchronous if queue is full)
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());

        // Fast shutdown for status updates
        executor.setWaitForTasksToCompleteOnShutdown(false);
        executor.setAwaitTerminationSeconds(5);

        executor.initialize();
        return executor;
    }
}
