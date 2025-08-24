package vn.edu.fpt.common.audit;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Configuration class to enable automatic audit logging via @AuditLog
 * annotation
 * 
 * To enable in your service, add @EnableAuditLogging to your main configuration
 * class:
 * 
 * @SpringBootApplication
 * @EnableAuditLogging
 *                     public class YourServiceApplication {
 *                     public static void main(String[] args) {
 *                     SpringApplication.run(YourServiceApplication.class,
 *                     args);
 *                     }
 *                     }
 */
@Configuration
@EnableAspectJAutoProxy
@ComponentScan(basePackages = "vn.edu.fpt.common.audit")
public class AuditLogConfiguration {
  // Configuration is handled by annotations
}
