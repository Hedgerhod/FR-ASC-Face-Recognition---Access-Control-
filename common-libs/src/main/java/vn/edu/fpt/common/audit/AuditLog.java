package vn.edu.fpt.common.audit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import vn.edu.fpt.model.enums.AuditActionType;

/**
 * Annotation to automatically log audit events for method execution
 * This annotation can be applied to methods that need audit logging
 * 
 * Usage examples:
 * 
 * @AuditLog(action = AuditActionType.CREATE, description = "User created
 *                  package")
 *                  public Package createPackage(CreatePackageRequest request) {
 *                  ... }
 * 
 * @AuditLog(action = AuditActionType.UPDATE, description = "Package status
 *                  updated",
 *                  resourceType = "Package", resourceIdParam = "packageId")
 *                  public void updatePackageStatus(UUID packageId,
 *                  PackageStatus status) { ... }
 * 
 * @AuditLog(action = AuditActionType.DELETE, description = "Package deleted",
 *                  userIdParam = "userId", systemAction = false)
 *                  public void deletePackage(UUID packageId, UUID userId) { ...
 *                  }
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AuditLog {

  /**
   * The audit action type
   */
  AuditActionType action();

  /**
   * Description of the action being performed
   * Supports SpEL expressions for dynamic content
   * Example: "Package #{#packageRequest.name} created"
   */
  String description();

  /**
   * Parameter name that contains the user ID
   * If not specified, will try to get from SecurityContext or X-User-Id header
   * Example: "userId", "request.userId"
   */
  String userIdParam() default "";

  /**
   * Resource type being operated on (e.g., "Package", "User", "Device")
   */
  String resourceType() default "";

  /**
   * Parameter name that contains the resource ID
   * Example: "packageId", "request.id", "result.id"
   */
  String resourceIdParam() default "";

  /**
   * Parameter name that contains the old value for update operations
   * Example: "oldValue", "existingPackage"
   */
  String oldValueParam() default "";

  /**
   * Parameter name that contains the new value for update operations
   * Example: "newValue", "request"
   */
  String newValueParam() default "";

  /**
   * Whether this is a system action (doesn't require authenticated user)
   * Default: false (requires authenticated user)
   */
  boolean systemAction() default false;

  /**
   * Whether to log on method success only
   * Default: true (only log successful executions)
   */
  boolean logOnSuccess() default true;

  /**
   * Whether to log on method failure/exception
   * Default: true (log failed executions)
   */
  boolean logOnFailure() default true;

  /**
   * Whether to include method parameters in the audit log details
   * Default: false (for security/privacy)
   */
  boolean includeParameters() default false;

  /**
   * Whether to include method return value in the audit log
   * Default: false (for security/privacy)
   */
  boolean includeReturnValue() default false;

  /**
   * Custom SpEL expression for extracting user ID from request context
   * Example: "#request.getUserId()", "@securityService.getCurrentUserId()"
   */
  String userIdExpression() default "";

  /**
   * Custom SpEL expression for extracting resource ID
   * Example: "#result.getId()", "#request.getResourceId()"
   */
  String resourceIdExpression() default "";
}
