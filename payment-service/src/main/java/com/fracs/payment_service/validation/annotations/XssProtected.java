package com.fracs.payment_service.validation.annotations;

import com.fracs.payment_service.validation.validators.XssProtectionValidator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * 🔒 SECURITY: XSS Protection Validation Annotation
 * 
 * Validates and sanitizes input fields to prevent XSS attacks:
 * - Removes dangerous HTML/JavaScript content
 * - Validates against XSS patterns
 * - Configurable sanitization level
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = XssProtectionValidator.class)
@Documented
public @interface XssProtected {
    
    String message() default "Field contains potentially dangerous content that could lead to XSS attacks";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Maximum allowed length after sanitization
     */
    int maxLength() default 500;
    
    /**
     * Whether to allow HTML tags (with sanitization)
     */
    boolean allowHtml() default false;
    
    /**
     * Whether to allow null values
     */
    boolean allowNull() default true;
}
