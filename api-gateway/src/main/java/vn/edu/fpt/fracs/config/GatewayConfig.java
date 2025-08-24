package vn.edu.fpt.fracs.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Gateway Configuration
 * This class configures beans for API Gateway
 */
@Configuration
public class GatewayConfig {

    /**
     * Add custom properties to the gateway configuration
     */
    @Bean
    public JwtProperties jwtProperties() {
        return new JwtProperties();
    }
}
