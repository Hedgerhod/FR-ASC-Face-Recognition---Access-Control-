package vn.edu.fpt.authorization.services;

import vn.edu.fpt.authorization.annotations.AttributeCheck;
import vn.edu.fpt.authorization.annotations.ResourceCheck;
import vn.edu.fpt.authorization.models.AuthorizationResult;
import vn.edu.fpt.authorization.models.PermissionContext;

/**
 * Interface for permission validation
 * Implementations handle the three layers of authorization
 */
public interface PermissionValidator {

  /**
   * Validate RBAC - Role-based access control
   * 
   * @param context Permission context
   * @return Authorization result
   */
  AuthorizationResult validateRBAC(PermissionContext context);

  /**
   * Validate ABAC - Attribute-based access control
   * 
   * @param context        Permission context
   * @param attributeCheck Attribute check to validate
   * @return Authorization result
   */
  AuthorizationResult validateABAC(PermissionContext context, AttributeCheck attributeCheck);

  /**
   * Validate Resource-based access control
   * 
   * @param context       Permission context
   * @param resourceCheck Resource check to validate
   * @return Authorization result
   */
  AuthorizationResult validateResourceAccess(PermissionContext context, ResourceCheck resourceCheck);

  /**
   * Validate all layers
   * 
   * @param context Permission context
   * @return Authorization result
   */
  AuthorizationResult validateAllLayers(PermissionContext context);
}
