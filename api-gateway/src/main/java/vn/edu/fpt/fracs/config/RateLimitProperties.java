package vn.edu.fpt.fracs.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

/**
 * Rate Limiting Configuration Properties
 */
@Data
@Component
@ConfigurationProperties(prefix = "fracs.rate-limit")
public class RateLimitProperties {

    /**
     * Global rate limiting settings
     */
    private Global global = new Global();

    /**
     * Service-specific rate limiting settings
     */
    private Map<String, ServiceLimit> services = new HashMap<>();

    @Data
    public static class Global {
        private int replenishRate = 10;
        private int burstCapacity = 20;
        private int requestedTokens = 1;
        private String keyResolver = "ipKeyResolver";
    }

    @Data
    public static class ServiceLimit {
        private int replenishRate;
        private int burstCapacity;
        private int requestedTokens = 1;
        private String keyResolver;
        private boolean enabled = true;
    }
}
