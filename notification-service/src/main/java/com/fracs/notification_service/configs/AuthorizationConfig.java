package com.fracs.notification_service.configs;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import vn.edu.fpt.authorization.config.EnhancedAuthorizationAutoConfiguration;

@Configuration
@Import(EnhancedAuthorizationAutoConfiguration.class)
public class AuthorizationConfig {
  // Enables Enhanced Authorization framework
  // Auto-configures all necessary components:
  // - EnhancedAuthorizationAspect
  // - UserContextResolver
  // - PermissionValidator
  // - NotificationResourceService (custom override)
}
