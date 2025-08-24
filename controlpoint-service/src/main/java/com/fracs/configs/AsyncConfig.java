package com.fracs.configs;

import java.util.concurrent.Executor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class AsyncConfig {

    @Bean(name = "importTaskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2); // Number of threads to keep alive even when idle
        executor.setMaxPoolSize(5); // Maximum number of threads
        executor.setQueueCapacity(100); // Queue capacity for waiting tasks
        executor.setThreadNamePrefix("import-");
        executor.initialize();
        return executor;
    }
}
