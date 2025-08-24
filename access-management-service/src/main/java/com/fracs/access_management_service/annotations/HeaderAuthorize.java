package com.fracs.access_management_service.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation for role-based authorization using the X-Roles header
 * from API Gateway.
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface HeaderAuthorize {
    /**
     * Specifies the roles required for access.
     * 
     * @return array of roles. Any one of these roles is sufficient for access.
     */
    String[] value() default {};
}
