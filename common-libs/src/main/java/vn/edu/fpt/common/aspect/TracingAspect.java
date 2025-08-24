package vn.edu.fpt.common.aspect;

import java.lang.reflect.Method;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import brave.Span;
import brave.Tracing;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.common.annotation.Traced;

/**
 * AOP Aspect for automatic span creation using @Traced annotation
 */
@Aspect
@Component
@Slf4j
@ConditionalOnProperty(value = "tracing.enabled", havingValue = "true", matchIfMissing = true)
public class TracingAspect {

    @Around("@annotation(vn.edu.fpt.common.annotation.Traced)")
    public Object traceMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Traced traced = method.getAnnotation(Traced.class);

        String operationName = traced.operationName().isEmpty()
                ? method.getDeclaringClass().getSimpleName() + "." + method.getName()
                : traced.operationName();

        Span span = Tracing.current().tracer().nextSpan().name(operationName).start();

        try {
            // Add custom tags
            for (String tag : traced.tags()) {
                String[] parts = tag.split("=", 2);
                if (parts.length == 2) {
                    span.tag(parts[0], parts[1]);
                }
            }

            // Add method information
            span.tag("method.class", method.getDeclaringClass().getSimpleName());
            span.tag("method.name", method.getName());

            // Add parameters if requested
            if (traced.includeParameters()) {
                Object[] args = joinPoint.getArgs();
                String[] paramNames = signature.getParameterNames();
                for (int i = 0; i < args.length && i < paramNames.length; i++) {
                    if (args[i] != null) {
                        span.tag("param." + paramNames[i], args[i].toString());
                    }
                }
            }

            // Execute the method
            Object result = joinPoint.proceed();

            // Add return value if requested
            if (traced.includeReturnValue() && result != null) {
                span.tag("return.value", result.toString());
            }

            span.tag("success", "true");
            return result;

        } catch (Exception e) {
            span.tag("error", e.getMessage());
            span.tag("success", "false");
            log.error("Error in traced method {}: {}", operationName, e.getMessage());
            throw e;
        } finally {
            span.finish();
        }
    }
}
