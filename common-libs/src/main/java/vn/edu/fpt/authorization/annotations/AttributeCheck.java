package vn.edu.fpt.authorization.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Attribute-based access control check
 * Validates user attributes against request parameters or context
 */
@Target({ ElementType.METHOD, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface AttributeCheck {

  /**
   * The attribute name to check (e.g., "customerId", "tenantId")
   */
  String attribute();

  /**
   * The parameter name in the method to compare against
   * If empty, will look for attribute in user context
   */
  String parameter() default "";

  /**
   * The operation to perform for comparison
   */
  AttributeOperation operation() default AttributeOperation.EQUALS;

  /**
   * Expected value (for static checks)
   * Can use SpEL expressions
   */
  String value() default "";

  /**
   * Whether this check is required or optional
   */
  boolean required() default true;

  /**
   * Custom error message for this specific check
   */
  String errorMessage() default "";
}
