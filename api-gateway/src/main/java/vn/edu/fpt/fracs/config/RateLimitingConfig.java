package vn.edu.fpt.fracs.config;

import java.net.InetSocketAddress;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import reactor.core.publisher.Mono;

/**
 * Rate Limiting Configuration
 * Defines different key resolvers for rate limiting
 */
@Configuration
public class RateLimitingConfig {

    /**
     * Get client IP address safely
     */
    private String getClientIp(org.springframework.http.server.reactive.ServerHttpRequest request) {
        InetSocketAddress remoteAddress = request.getRemoteAddress();
        if (remoteAddress != null && remoteAddress.getAddress() != null) {
            return remoteAddress.getAddress().getHostAddress();
        }
        return "unknown";
    }

    /**
     * IP-based Key Resolver
     * Rate limiting based on client IP address
     */
    @Bean
    @Primary
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            String clientIp = getClientIp(exchange.getRequest());
            return Mono.just(clientIp);
        };
    }

    /**
     * User-based Key Resolver
     * Rate limiting based on authenticated user ID
     */
    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            // Try to get user ID from JWT token in header
            String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            if (userId != null && !userId.isEmpty()) {
                return Mono.just("user:" + userId);
            }

            // Fallback to IP if no user ID available
            String clientIp = getClientIp(exchange.getRequest());
            return Mono.just("ip:" + clientIp);
        };
    }

    /**
     * API Key-based Key Resolver
     * Rate limiting based on API key
     */
    @Bean
    public KeyResolver apiKeyResolver() {
        return exchange -> {
            String apiKey = exchange.getRequest().getHeaders().getFirst("X-API-Key");
            if (apiKey != null && !apiKey.isEmpty()) {
                return Mono.just("api:" + apiKey);
            }

            // Fallback to IP if no API key
            String clientIp = getClientIp(exchange.getRequest());
            return Mono.just("ip:" + clientIp);
        };
    }

    /**
     * Path-based Key Resolver
     * Rate limiting based on request path
     */
    @Bean
    public KeyResolver pathKeyResolver() {
        return exchange -> {
            String path = exchange.getRequest().getPath().value();
            String clientIp = getClientIp(exchange.getRequest());
            return Mono.just(clientIp + ":" + path);
        };
    }
}
