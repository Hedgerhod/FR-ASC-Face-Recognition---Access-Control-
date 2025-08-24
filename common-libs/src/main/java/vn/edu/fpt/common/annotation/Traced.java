package vn.edu.fpt.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to automatically create spans for method execution
 * Usage: @Traced(operationName = "user-authentication", tags = {"action=login",
 * "service=user"})
 */
@Target({ ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
public @interface Traced {

    /**
     * The name of the span operation
     */
    String operationName() default "";

    /**
     * Tags to add to the span in format "key=value"
     */
    String[] tags() default {};

    /**
     * Whether to include method parameters as span tags
     */
    boolean includeParameters() default false;

    /**
     * Whether to include return value as span tag
     */
    boolean includeReturnValue() default false;
}
