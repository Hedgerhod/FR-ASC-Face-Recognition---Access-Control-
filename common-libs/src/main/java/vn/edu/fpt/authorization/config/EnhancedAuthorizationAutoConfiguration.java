package vn.edu.fpt.authorization.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Auto-configuration for Enhanced Authorization Framework
 * This configuration class enables the enhanced authorization system
 */
@Configuration
@EnableAspectJAutoProxy
@ComponentScan(basePackages = "vn.edu.fpt.authorization")
@ConditionalOnProperty(prefix = "fracs.authorization", name = "enabled", havingValue = "true", matchIfMissing = true)
public class EnhancedAuthorizationAutoConfiguration {

  // This class automatically scans and configures all authorization components
  // when the authorization framework is enabled
}
