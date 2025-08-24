package vn.edu.fpt.authorization.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Resource-based access control check
 * Validates user's ownership or association with specific resources
 */
@Target({ ElementType.METHOD, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface ResourceCheck {

  /**
   * The resource type to check (e.g., "CustomerPackage", "ControlPoint")
   */
  String resourceType();

  /**
   * The parameter name containing the resource ID
   */
  String resourceIdParameter();

  /**
   * The type of relationship to validate
   */
  ResourceRelation relation() default ResourceRelation.OWNER;

  /**
   * Whether this check is required or optional
   */
  boolean required() default true;

  /**
   * Custom error message for this specific check
   */
  String errorMessage() default "";

  /**
   * Additional context parameters that might be needed for validation
   */
  String[] contextParameters() default {};
}
