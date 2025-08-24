package vn.edu.fpt.authorization.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Enhanced Authorization annotation supporting RBAC, ABAC, and Resource-based
 * access control
 * This annotation combines all three layers of security checks for
 * comprehensive access control
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface EnhancedAuthorize {

  /**
   * RBAC Layer: Required roles for access
   * User must have at least one of these roles
   */
  String[] roles() default {};

  /**
   * ABAC Layer: Attribute-based checks
   * Supports expressions like: "customerId", "tenantId", "locationId"
   */
  AttributeCheck[] attributes() default {};

  /**
   * Resource-based Layer: Ownership/association checks
   * Validates user's relationship with specific resources
   */
  ResourceCheck[] resources() default {};

  /**
   * Whether all conditions must be met (AND) or any condition (OR)
   * Default is AND - all layers must pass
   */
  LogicalOperator operator() default LogicalOperator.AND;

  /**
   * Custom error message when authorization fails
   */
  String errorMessage() default "Access denied: Insufficient permissions";

  /**
   * Whether to log authorization attempts for auditing
   */
  boolean auditLog() default true;
}
