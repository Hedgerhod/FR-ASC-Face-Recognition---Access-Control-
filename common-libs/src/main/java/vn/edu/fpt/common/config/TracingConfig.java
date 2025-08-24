package vn.edu.fpt.common.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import brave.sampler.Sampler;

/**
 * Configuration for distributed tracing using Brave and Zipkin
 */
@Configuration
@EnableConfigurationProperties(TracingProperties.class)
public class TracingConfig {

    private final TracingProperties tracingProperties;

    public TracingConfig(TracingProperties tracingProperties) {
        this.tracingProperties = tracingProperties;
    }

    /**
     * Sampler determines what percentage of traces to send to Zipkin
     * For development: 1.0 (100%)
     * For production: 0.1 (10%) or lower
     */
    @Bean
    public Sampler alwaysSampler() {
        return Sampler.create(tracingProperties.getSampling().getProbability());
    }

    /**
     * Custom trace configuration for specific scenarios
     */
    @Bean
    @ConditionalOnProperty(value = "tracing.enabled", havingValue = "true", matchIfMissing = true)
    public TracingCustomizer tracingCustomizer() {
        return new TracingCustomizer();
    }
}
