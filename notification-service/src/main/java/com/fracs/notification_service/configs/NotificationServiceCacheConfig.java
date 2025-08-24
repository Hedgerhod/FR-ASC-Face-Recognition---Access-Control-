package com.fracs.notification_service.configs;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import lombok.extern.slf4j.Slf4j;

/**
 * Cache Configuration for Notification Service
 * Provides caching at repository layer for notification operations
 */
@Configuration
@EnableCaching
@Slf4j
public class NotificationServiceCacheConfig {

  @Value("${cache.notification.ttl.hours:12}")
  private int notificationCacheTtlHours;

  @Value("${cache.notification-template.ttl.hours:24}")
  private int notificationTemplateCacheTtlHours;

  @Value("${cache.user-preferences.ttl.hours:6}")
  private int userPreferencesCacheTtlHours;

  /**
   * Redis Cache Manager with proper serialization for notification data
   */
  @Bean("notificationServiceCacheManager")
  @ConditionalOnProperty(name = "cache.resilient.enabled", havingValue = "false", matchIfMissing = true)
  public CacheManager notificationServiceCacheManager(RedisConnectionFactory redisConnectionFactory) {
    // Create ObjectMapper with Java 8 time support and proper typing
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    objectMapper.findAndRegisterModules();
    // Enable default typing to handle polymorphic types properly
    objectMapper.activateDefaultTyping(
        objectMapper.getPolymorphicTypeValidator(),
        ObjectMapper.DefaultTyping.NON_FINAL);

    GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(objectMapper);

    // Medium TTL for notifications
    RedisCacheConfiguration notificationCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofHours(notificationCacheTtlHours))
        .serializeKeysWith(RedisSerializationContext.SerializationPair
            .fromSerializer(new StringRedisSerializer()))
        .serializeValuesWith(RedisSerializationContext.SerializationPair
            .fromSerializer(jsonSerializer));

    // Long TTL for notification templates (rarely change)
    RedisCacheConfiguration templateCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofHours(notificationTemplateCacheTtlHours))
        .serializeKeysWith(RedisSerializationContext.SerializationPair
            .fromSerializer(new StringRedisSerializer()))
        .serializeValuesWith(RedisSerializationContext.SerializationPair
            .fromSerializer(jsonSerializer));

    // Medium TTL for user preferences
    RedisCacheConfiguration userPreferencesCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofHours(userPreferencesCacheTtlHours))
        .serializeKeysWith(RedisSerializationContext.SerializationPair
            .fromSerializer(new StringRedisSerializer()))
        .serializeValuesWith(RedisSerializationContext.SerializationPair
            .fromSerializer(jsonSerializer));

    log.info(
        "Configured Redis cache manager for Notification Service with TTL: {} hours for notifications, {} hours for templates, {} hours for user preferences",
        notificationCacheTtlHours, notificationTemplateCacheTtlHours, userPreferencesCacheTtlHours);

    return RedisCacheManager.builder(redisConnectionFactory)
        .cacheDefaults(notificationCacheConfig)
        .withCacheConfiguration("notifications", notificationCacheConfig)
        .withCacheConfiguration("notificationTemplates", templateCacheConfig)
        .withCacheConfiguration("userPreferences", userPreferencesCacheConfig)
        .build();
  }

  /**
   * Redis Template for notification service with proper serialization
   */
  @Bean("notificationServiceRedisTemplate")
  public RedisTemplate<String, Object> notificationServiceRedisTemplate(RedisConnectionFactory connectionFactory) {
    RedisTemplate<String, Object> template = new RedisTemplate<>();
    template.setConnectionFactory(connectionFactory);

    // Use String serializer for keys
    template.setKeySerializer(new StringRedisSerializer());
    template.setHashKeySerializer(new StringRedisSerializer());

    // Use JSON serializer for values with Java 8 time support
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    objectMapper.findAndRegisterModules();
    objectMapper.activateDefaultTyping(
        objectMapper.getPolymorphicTypeValidator(),
        ObjectMapper.DefaultTyping.NON_FINAL);

    GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(objectMapper);
    template.setValueSerializer(jsonSerializer);
    template.setHashValueSerializer(jsonSerializer);

    template.afterPropertiesSet();

    log.info("Configured Redis template for Notification Service with proper serialization");
    return template;
  }

  /**
   * Cache Redis Template - Required by CacheService in common-libs
   */
  @Bean("cacheRedisTemplate")
  public RedisTemplate<String, Object> cacheRedisTemplate(RedisConnectionFactory connectionFactory) {
    return notificationServiceRedisTemplate(connectionFactory);
  }
}
