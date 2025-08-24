package com.fracs.package_service.configs;

import java.util.TimeZone;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

import jakarta.annotation.PostConstruct;

@Configuration
public class SchedulingConfig implements SchedulingConfigurer {

    @PostConstruct
    public void init() {
        // Set the default timezone for the application
        // You can change this to your desired timezone
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
    }

    @Override
    public void configureTasks(@org.springframework.lang.NonNull ScheduledTaskRegistrar taskRegistrar) {
        ThreadPoolTaskScheduler taskScheduler = new ThreadPoolTaskScheduler();
        taskScheduler.setPoolSize(2);
        taskScheduler.setThreadNamePrefix("scheduled-task-");
        taskScheduler.setDaemon(true);
        taskScheduler.initialize();
        taskRegistrar.setTaskScheduler(taskScheduler);
    }
}
