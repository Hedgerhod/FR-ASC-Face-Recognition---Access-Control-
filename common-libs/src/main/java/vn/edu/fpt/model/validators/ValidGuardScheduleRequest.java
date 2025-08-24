package vn.edu.fpt.model.validators;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = GuardScheduleRequestValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidGuardScheduleRequest {
    String message() default "Invalid guard schedule request format";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
