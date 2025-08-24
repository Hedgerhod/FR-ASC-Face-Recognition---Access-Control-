package vn.edu.fpt.fracs.filters;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import reactor.core.publisher.Mono;

/**
 * Global filter to handle rate limiting responses
 */
@Component
public class RateLimitResponseFilter implements GlobalFilter, Ordered {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            ServerHttpResponse response = exchange.getResponse();

            // Check if response is rate limited (429 Too Many Requests)
            if (response.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                // Add custom headers for rate limiting info
                response.getHeaders().add("X-RateLimit-Retry-After", "60");
                response.getHeaders().add("X-RateLimit-Limit", "10");
                response.getHeaders().add("X-RateLimit-Remaining", "0");
            }
        }));
    }

    /**
     * Create a custom response body for rate limit exceeded
     */
    private DataBuffer createRateLimitResponse(ServerHttpResponse response) {
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("error", "Rate limit exceeded");
        responseBody.put("message", "Too many requests. Please try again later.");
        responseBody.put("status", HttpStatus.TOO_MANY_REQUESTS.value());
        responseBody.put("timestamp", LocalDateTime.now());
        responseBody.put("retryAfter", "60 seconds");

        try {
            String json = objectMapper.writeValueAsString(responseBody);
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            response.getHeaders().setContentLength(bytes.length);

            return response.bufferFactory().wrap(bytes);
        } catch (JsonProcessingException e) {
            // Fallback to simple string response
            String fallback = "{\"error\":\"Rate limit exceeded\"}";
            return response.bufferFactory().wrap(fallback.getBytes(StandardCharsets.UTF_8));
        }
    }

    @Override
    public int getOrder() {
        return -1; // Execute after other filters
    }
}
