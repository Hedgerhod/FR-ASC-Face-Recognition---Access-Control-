package vn.edu.fpt.common.cache.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.common.cache.CacheService;
import vn.edu.fpt.common.cache.RedisHealthChecker;
import vn.edu.fpt.common.cache.ResilientCacheManager;

/**
 * Resilient Cache Configuration
 * This configuration provides automatic fallback to database when Redis is
 * unavailable
 * 
 * To enable this configuration, add the following property to your
 * application.yml:
 * cache:
 * resilient:
 * enabled: true
 */
@Configuration
@EnableCaching
@EnableScheduling
@ConditionalOnProperty(name = "cache.resilient.enabled", havingValue = "true", matchIfMissing = false)
@Slf4j
public class ResilientCacheConfiguration {

    /**
     * Redis Template for cache operations with proper serialization
     */
    @Bean("resilientCacheRedisTemplate")
    public RedisTemplate<String, Object> resilientCacheRedisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // Use String serializer for keys
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

        // Use JSON serializer for values with Java 8 time support
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.findAndRegisterModules();
        // IMPORTANT: Enable default typing so polymorphic types are preserved.
        // Without this, values may deserialize as LinkedHashMap and cause
        // ClassCastException
        // when Spring Cache expects the original return type (e.g., ControlPoint).
        objectMapper.activateDefaultTyping(
                objectMapper.getPolymorphicTypeValidator(),
                ObjectMapper.DefaultTyping.NON_FINAL);

        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(objectMapper);
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();

        log.info("Configured Redis template for resilient caching with Java 8 time support and polymorphic typing");
        return template;
    }

    /**
     * Redis Health Checker - monitors Redis availability
     */
    @Bean("cacheRedisHealthChecker")
    public RedisHealthChecker redisHealthChecker(
            @Qualifier("resilientCacheRedisTemplate") RedisTemplate<String, Object> redisTemplate) {
        log.info("Configured Redis health checker with automatic monitoring");
        return new RedisHealthChecker(redisTemplate);
    }

    /**
     * Cache Service - provides cache operations with fallback
     */
    @Bean("commonCacheService")
    public CacheService cacheService(
            @Qualifier("resilientCacheRedisTemplate") RedisTemplate<String, Object> redisTemplate,
            @Qualifier("cacheRedisHealthChecker") RedisHealthChecker redisHealthChecker) {
        log.info("Configured cache service with Redis fallback mechanism");
        return new CacheService(redisTemplate, redisHealthChecker);
    }

    /**
     * Resilient Cache Manager - creates resilient caches with fallback behavior
     */
    @Bean("resilientCacheManager")
    @Primary
    public CacheManager cacheManager(@Qualifier("commonCacheService") CacheService cacheService) {
        log.info(
                "Configured resilient cache manager - cache operations will automatically fallback to database when Redis is unavailable");
        return new ResilientCacheManager(cacheService);
    }
}
