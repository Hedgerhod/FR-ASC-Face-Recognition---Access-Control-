package com.fracs.user_service.configs;

import com.fracs.user_service.services.VerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;


@Configuration
@EnableScheduling
public class SchedulingConfig {

    @Autowired
    private VerificationService verificationService;

    /**
     * Scheduled task to clean up expired verification tokens
     * Runs every day at 2:00 AM
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupExpiredTokens() {
        verificationService.cleanupExpiredTokens();
    }
}
