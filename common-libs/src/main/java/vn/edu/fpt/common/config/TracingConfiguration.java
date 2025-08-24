package vn.edu.fpt.common.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.tracing.Tracer;
import lombok.extern.slf4j.Slf4j;

/**
 * Configuration for distributed tracing - provides fallback beans if tracing
 * auto-configuration fails
 */
@Slf4j
@Configuration
public class TracingConfiguration {

    /**
     * Provide a fallback ObservationRegistry if auto-configuration fails
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(ObservationRegistry.class)
    public ObservationRegistry observationRegistry() {
        log.info("Creating fallback ObservationRegistry for tracing");
        return ObservationRegistry.create();
    }

    /**
     * Log tracing configuration status
     */
    @Bean
    public TracingStatusLogger tracingStatusLogger(
            ObservationRegistry observationRegistry,
            Tracer tracer) {
        return new TracingStatusLogger(observationRegistry, tracer);
    }

    public static class TracingStatusLogger {
        private final ObservationRegistry observationRegistry;
        private final Tracer tracer;

        public TracingStatusLogger(ObservationRegistry observationRegistry, Tracer tracer) {
            this.observationRegistry = observationRegistry;
            this.tracer = tracer;
            logTracingStatus();
        }

        private void logTracingStatus() {
            log.info("Tracing Configuration Status:");
            log.info("- ObservationRegistry: {}", observationRegistry != null ? "Available" : "Not Available");
            log.info("- Tracer: {}", tracer != null ? "Available" : "Not Available");
        }
    }
}
