package vn.edu.fpt.fracs.commonlibs.config;

import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import io.micrometer.core.aop.TimedAspect;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.config.MeterFilter;

/**
 * Metrics configuration for FRACS microservices
 * Configures Micrometer with Prometheus registry for monitoring
 */
@Configuration
@EnableAspectJAutoProxy
public class MetricsConfig {

    /**
     * Configure meter registry with common tags
     */
    @Bean
    MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
        return registry -> registry.config()
                .commonTags("application", "fracs")
                .commonTags("region", "asia-southeast")
                .meterFilter(MeterFilter.deny(id -> {
                    // Filter out some noisy metrics
                    String name = id.getName();
                    return name.startsWith("jvm.threads.") ||
                            name.startsWith("process.") ||
                            name.startsWith("system.cpu.count");
                }));
    }

    /**
     * Enable @Timed annotation support
     */
    @Bean
    public TimedAspect timedAspect(MeterRegistry registry) {
        return new TimedAspect(registry);
    }
}
