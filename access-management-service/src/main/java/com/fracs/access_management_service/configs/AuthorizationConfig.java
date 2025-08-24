package com.fracs.access_management_service.configs;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import vn.edu.fpt.authorization.config.EnhancedAuthorizationAutoConfiguration;

/**
 * Configuration to enable the enhanced authorization framework
 */
@Configuration
@Import(EnhancedAuthorizationAutoConfiguration.class)
public class AuthorizationConfig {
  // The @Import annotation will automatically configure all the necessary beans
  // for the enhanced authorization framework including:
  // - EnhancedAuthorizationAspect
  // - DefaultUserContextResolver
  // - DefaultPermissionValidator
  // - Default implementations of all services
  //
  // Our custom AccessManagementResourceService will automatically override
  // the default ResourceAccessService due to Spring's bean precedence
}
