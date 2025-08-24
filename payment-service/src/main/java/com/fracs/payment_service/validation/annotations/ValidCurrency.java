package com.fracs.payment_service.validation.annotations;

import com.fracs.payment_service.validation.validators.CurrencyValidator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * 🔒 SECURITY: Currency Code Validation Annotation
 * 
 * Validates that currency code follows ISO 4217 standard:
 * - Only supported currency codes
 * - Case-insensitive validation
 * - Prevents injection attacks through currency field
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CurrencyValidator.class)
@Documented
public @interface ValidCurrency {
    
    String message() default "Currency code must be a valid ISO 4217 code from supported list";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Whether to allow null values
     */
    boolean allowNull() default false;
}
