package com.fracs.access_control_service.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuration cho async processing
 * Tối ưu hóa cho face recognition với thread pool riêng biệt
 */
@Configuration
@EnableAsync
public class AsyncConfig {
    
    @Bean(name = "faceRecognitionExecutor")
    public Executor faceRecognitionExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5); // Số thread cơ bản
        executor.setMaxPoolSize(20); // Số thread tối đa
        executor.setQueueCapacity(100); // Queue capacity
        executor.setThreadNamePrefix("FaceRecognition-");
        executor.setKeepAliveSeconds(60); // Giữ thread sống 60s
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "asyncExecutor")
    public Executor asyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(50);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("Async-");
        executor.setKeepAliveSeconds(60);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
} 