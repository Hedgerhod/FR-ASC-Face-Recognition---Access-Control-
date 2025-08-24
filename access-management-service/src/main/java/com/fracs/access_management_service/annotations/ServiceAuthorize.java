package com.fracs.access_management_service.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation for service-to-service authorization
 * This ensures only internal microservices can call these endpoints
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface ServiceAuthorize {
    /**
     * Determines if the API key validation is required
     * Set to false if you want to disable service authorization for testing or
     * debugging
     */
    boolean required() default true;
}
