package vn.edu.fpt.authorization.services;

import vn.edu.fpt.authorization.models.UserContext;

/**
 * Interface for user context resolution
 * Implementations should extract user context from request headers, JWT tokens,
 * etc.
 */
public interface UserContextResolver {

  /**
   * Resolve user context from current request
   * 
   * @return UserContext containing user information and permissions
   */
  UserContext resolveUserContext();

  /**
   * Resolve user context with additional parameters
   * 
   * @param additionalParams Additional parameters that might be needed
   * @return UserContext containing user information and permissions
   */
  UserContext resolveUserContext(Object... additionalParams);

  /**
   * Check if user context can be resolved
   * 
   * @return true if context can be resolved, false otherwise
   */
  boolean canResolveContext();
}
