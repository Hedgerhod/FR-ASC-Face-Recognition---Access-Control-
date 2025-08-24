package vn.edu.fpt.fracs.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

/**
 * Controller to monitor and manage rate limiting
 */
@RestController
@RequestMapping("/api/rate-limit")
public class RateLimitController {

    private final ReactiveRedisTemplate<String, String> redisTemplate;

    public RateLimitController(
            @Qualifier("reactiveRedisTemplate") ReactiveRedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Get rate limit status for a specific key
     */
    @GetMapping("/status/{key}")
    public Mono<ResponseEntity<Map<String, Object>>> getRateLimitStatus(@PathVariable String key) {
        return redisTemplate.opsForValue()
                .get("request_rate_limiter." + key)
                .map(value -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("key", key);
                    response.put("remaining", value);
                    response.put("status", "active");
                    return ResponseEntity.ok(response);
                })
                .defaultIfEmpty(ResponseEntity.ok(createDefaultResponse(key)));
    }

    /**
     * Reset rate limit for a specific key (admin only)
     */
    @DeleteMapping("/reset/{key}")
    public Mono<ResponseEntity<Map<String, Object>>> resetRateLimit(@PathVariable String key) {
        return redisTemplate.delete("request_rate_limiter." + key)
                .map(deleted -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("key", key);
                    response.put("reset", deleted > 0);
                    response.put("message",
                            deleted > 0 ? "Rate limit reset successfully" : "No rate limit found for key");
                    return ResponseEntity.ok(response);
                });
    }

    /**
     * Get all active rate limit keys
     */
    @GetMapping("/active")
    public Mono<ResponseEntity<Map<String, Object>>> getActiveRateLimits() {
        return redisTemplate.keys("request_rate_limiter.*")
                .collectList()
                .map(keys -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("activeKeys", keys);
                    response.put("count", keys.size());
                    return ResponseEntity.ok(response);
                });
    }

    private Map<String, Object> createDefaultResponse(String key) {
        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("remaining", "unlimited");
        response.put("status", "inactive");
        return response;
    }
}
