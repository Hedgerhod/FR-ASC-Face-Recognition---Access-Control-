package vn.edu.fpt.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import vn.edu.fpt.clients.AuditLogServiceClient;

/**
 * Auto configuration for Audit Log Service Client
 * This can be enabled/disabled via application properties
 */
@Configuration
@ConditionalOnProperty(prefix = "audit.logging", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AuditLogAutoConfiguration {

  @Bean
  @ConditionalOnProperty(prefix = "audit.logging", name = "enabled", havingValue = "true", matchIfMissing = true)
  public AuditLogServiceClient auditLogServiceClient(RestTemplate restTemplate) {
    return new AuditLogServiceClient();
  }

  /**
   * Configuration for disabled audit logging
   * Returns a no-op implementation when audit logging is disabled
   */
  @Configuration
  @ConditionalOnProperty(prefix = "audit.logging", name = "enabled", havingValue = "false")
  static class DisabledAuditLogConfiguration {

    @Bean
    public AuditLogServiceClient auditLogServiceClient() {
      return new NoOpAuditLogServiceClient();
    }
  }

  /**
   * No-operation implementation of AuditLogServiceClient
   * Used when audit logging is disabled
   */
  static class NoOpAuditLogServiceClient extends AuditLogServiceClient {
    // All methods would do nothing - just return empty/default responses
    // This is useful for development or when audit logging needs to be disabled
  }
}
