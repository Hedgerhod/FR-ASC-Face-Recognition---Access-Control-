package vn.edu.fpt.common.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import lombok.extern.slf4j.Slf4j;

/**
 * Custom tracing configuration and utilities using Spring Boot 3+ Micrometer
 * Observation API
 */
@Slf4j
@Component
public class TracingCustomizer {

    @Autowired(required = false)
    private ObservationRegistry observationRegistry;

    @Autowired(required = false)
    private Tracer tracer;

    /**
     * Configure MDC (Mapped Diagnostic Context) for logging trace information
     * Note: With Spring Boot 3+, MDC is automatically configured when
     * micrometer-tracing is present
     */
    public void configureMDC() {
        if (tracer != null) {
            log.info("Tracer is available - MDC will be automatically configured for trace context logging");
        } else {
            log.warn("No tracer found - tracing may not be properly configured");
        }
    }

    /**
     * Create custom span for business logic tracing using Micrometer Observation
     * API
     */
    public void createCustomSpan(String operationName, Runnable operation) {
        if (observationRegistry != null) {
            Observation.createNotStarted(operationName, observationRegistry)
                    .lowCardinalityKeyValue("operation.name", operationName)
                    .observe(() -> {
                        try {
                            operation.run();
                        } catch (Exception e) {
                            log.error("Error in custom span '{}': {}", operationName, e.getMessage(), e);
                            throw e;
                        }
                    });
        } else if (tracer != null) {
            // Fallback to direct tracer usage if available
            Span span = tracer.nextSpan().name(operationName).start();
            try {
                span.tag("custom.operation", operationName);
                operation.run();
            } catch (Exception e) {
                span.tag("error", e.getMessage());
                log.error("Error in custom span '{}': {}", operationName, e.getMessage(), e);
                throw e;
            } finally {
                span.end();
            }
        } else {
            log.warn("No observation registry or tracer available - executing operation without tracing");
            operation.run();
        }
    }
}
