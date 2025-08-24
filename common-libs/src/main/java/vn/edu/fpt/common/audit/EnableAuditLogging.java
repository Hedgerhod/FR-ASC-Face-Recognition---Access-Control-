package vn.edu.fpt.common.audit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.context.annotation.Import;

/**
 * Annotation to enable automatic audit logging in your Spring Boot application
 * 
 * Usage:
 * 
 * @SpringBootApplication
 * @EnableAuditLogging
 *                     public class YourServiceApplication {
 *                     public static void main(String[] args) {
 *                     SpringApplication.run(YourServiceApplication.class,
 *                     args);
 *                     }
 *                     }
 * 
 *                     This will automatically enable:
 *                     - @AuditLog annotation processing
 *                     - AspectJ auto proxy for audit aspects
 *                     - Component scanning for audit logging components
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Import(AuditLogConfiguration.class)
public @interface EnableAuditLogging {
}
