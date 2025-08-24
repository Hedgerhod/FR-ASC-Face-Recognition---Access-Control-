package com.fracs.payment_service.configs;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Database configuration for Payment Service
 * Enables JPA repositories and entity scanning for common-libs entities
 */
@Configuration
@EnableJpaRepositories(basePackages = "com.fracs.payment_service.repositories")
@EntityScan(basePackages = {
        "vn.edu.fpt.model.entities", // Common-libs entities
        "com.fracs.payment_service.entities" // Local entities if any
})
@EnableTransactionManagement
public class DatabaseConfig {
    // Configuration is done via annotations
}
