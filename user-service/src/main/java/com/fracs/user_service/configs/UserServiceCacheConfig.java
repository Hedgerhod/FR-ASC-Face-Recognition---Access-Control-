package com.fracs.user_service.configs;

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
 * Enhanced Cache Configuration specifically for User Service
 * This configuration provides caching at repository layer to avoid
 * ResponseEntity serialization issues
 */
@Configuration
@EnableCaching
@Slf4j
public class UserServiceCacheConfig {

  @Value("${cache.user.ttl.hours:2}")
  private int userCacheTtlHours;

  @Value("${cache.users-list.ttl.minutes:30}")
  private int usersListCacheTtlMinutes;

  /**
   * Redis Cache Manager with proper serialization for user data
   */
  @Bean("userServiceCacheManager")
  @ConditionalOnProperty(name = "cache.resilient.enabled", havingValue = "false", matchIfMissing = true)
  public CacheManager userServiceCacheManager(RedisConnectionFactory redisConnectionFactory) {
    // Create ObjectMapper with Java 8 time support and proper typing
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    objectMapper.findAndRegisterModules();
    // Enable default typing to handle polymorphic types properly
    objectMapper.activateDefaultTyping(
        objectMapper.getPolymorphicTypeValidator(),
        ObjectMapper.DefaultTyping.NON_FINAL);

    GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(objectMapper);

    // Default cache configuration for user entities (longer TTL)
    RedisCacheConfiguration userCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofHours(userCacheTtlHours))
        .serializeKeysWith(RedisSerializationContext.SerializationPair
            .fromSerializer(new StringRedisSerializer()))
        .serializeValuesWith(RedisSerializationContext.SerializationPair
            .fromSerializer(jsonSerializer));

    // Shorter TTL for frequently changing user lists
    RedisCacheConfiguration usersListCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofMinutes(usersListCacheTtlMinutes))
        .serializeKeysWith(RedisSerializationContext.SerializationPair
            .fromSerializer(new StringRedisSerializer()))
        .serializeValuesWith(RedisSerializationContext.SerializationPair
            .fromSerializer(jsonSerializer));

    log.info("Configured Redis cache manager for User Service with TTL: {} hours for users, {} minutes for user lists",
        userCacheTtlHours, usersListCacheTtlMinutes);

    return RedisCacheManager.builder(redisConnectionFactory)
        .cacheDefaults(userCacheConfig)
        .withCacheConfiguration("usersCache", usersListCacheConfig)
        .withCacheConfiguration("userByUsernameCache", userCacheConfig)
        .withCacheConfiguration("userByEmailCache", userCacheConfig)
        .withCacheConfiguration("userByPersonIdCache", userCacheConfig)
        .withCacheConfiguration("usersByPersonIdsAndRoleCache", usersListCacheConfig)
        .build();
  }

  /**
   * Redis Template for user service with proper serialization
   */
  @Bean("userServiceRedisTemplate")
  public RedisTemplate<String, Object> userServiceRedisTemplate(RedisConnectionFactory connectionFactory) {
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

    log.info("Configured Redis template for User Service with proper serialization");
    return template;
  }

  /**
   * Cache Redis Template - Required by CacheService in common-libs
   */
  @Bean("cacheRedisTemplate")
  public RedisTemplate<String, Object> cacheRedisTemplate(RedisConnectionFactory connectionFactory) {
    return userServiceRedisTemplate(connectionFactory);
  }
}
