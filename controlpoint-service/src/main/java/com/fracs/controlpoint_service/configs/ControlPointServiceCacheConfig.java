package com.fracs.controlpoint_service.configs;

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
 * Cache Configuration for Control Point Service
 * Provides caching at repository layer for control point operations
 */
@Configuration
@EnableCaching
@Slf4j
public class ControlPointServiceCacheConfig {

  @Value("${cache.controlpoint.ttl.hours:2}")
  private int controlPointCacheTtlHours;

  @Value("${cache.access-logs.ttl.hours:24}")
  private int accessLogsCacheTtlHours;

  @Value("${cache.device-status.ttl.minutes:15}")
  private int deviceStatusCacheTtlMinutes;

  /**
   * Redis Cache Manager with proper serialization for control point data
   */
  @Bean("controlPointServiceCacheManager")
  @ConditionalOnProperty(name = "cache.resilient.enabled", havingValue = "false", matchIfMissing = true)
  public CacheManager controlPointServiceCacheManager(RedisConnectionFactory redisConnectionFactory) {
    // Create ObjectMapper with Java 8 time support and proper typing
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    objectMapper.findAndRegisterModules();
    // Enable default typing to handle polymorphic types properly
    objectMapper.activateDefaultTyping(
        objectMapper.getPolymorphicTypeValidator(),
        ObjectMapper.DefaultTyping.NON_FINAL);

    GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(objectMapper);

    // Short TTL for control points (may change during configuration)
    RedisCacheConfiguration controlPointCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofHours(controlPointCacheTtlHours))
        .serializeKeysWith(RedisSerializationContext.SerializationPair
            .fromSerializer(new StringRedisSerializer()))
        .serializeValuesWith(RedisSerializationContext.SerializationPair
            .fromSerializer(jsonSerializer));

    // Long TTL for access logs (historical data)
    RedisCacheConfiguration accessLogsCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofHours(accessLogsCacheTtlHours))
        .serializeKeysWith(RedisSerializationContext.SerializationPair
            .fromSerializer(new StringRedisSerializer()))
        .serializeValuesWith(RedisSerializationContext.SerializationPair
            .fromSerializer(jsonSerializer));

    // Very short TTL for device status (real-time data)
    RedisCacheConfiguration deviceStatusCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofMinutes(deviceStatusCacheTtlMinutes))
        .serializeKeysWith(RedisSerializationContext.SerializationPair
            .fromSerializer(new StringRedisSerializer()))
        .serializeValuesWith(RedisSerializationContext.SerializationPair
            .fromSerializer(jsonSerializer));

    log.info(
        "Configured Redis cache manager for Control Point Service with TTL: {} hours for control points, {} hours for access logs, {} minutes for device status",
        controlPointCacheTtlHours, accessLogsCacheTtlHours, deviceStatusCacheTtlMinutes);

    return RedisCacheManager.builder(redisConnectionFactory)
        .cacheDefaults(controlPointCacheConfig)
        .withCacheConfiguration("controlPoints", controlPointCacheConfig)
        .withCacheConfiguration("accessLogs", accessLogsCacheConfig)
        .withCacheConfiguration("deviceStatus", deviceStatusCacheConfig)
        .build();
  }

  /**
   * Redis Template for control point service with proper serialization
   */
  @Bean("controlPointServiceRedisTemplate")
  public RedisTemplate<String, Object> controlPointServiceRedisTemplate(RedisConnectionFactory connectionFactory) {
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

    log.info("Configured Redis template for Control Point Service with proper serialization");
    return template;
  }

  /**
   * Cache Redis Template - Required by CacheService in common-libs
   */
  @Bean("cacheRedisTemplate")
  public RedisTemplate<String, Object> cacheRedisTemplate(RedisConnectionFactory connectionFactory) {
    return controlPointServiceRedisTemplate(connectionFactory);
  }
}
