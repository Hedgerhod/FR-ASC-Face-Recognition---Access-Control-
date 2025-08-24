package com.fracs.access_management_service.configs;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Qualifier;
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
import vn.edu.fpt.common.cache.CacheService;
import vn.edu.fpt.common.cache.RedisHealthChecker;

/**
 * Enhanced Cache Configuration specifically for Access Management Service
 * This configuration provides caching at repository layer for role operations
 */
@Configuration
@EnableCaching
@Slf4j
public class AccessManagementServiceCacheConfig {

  @Value("${cache.role.ttl.hours:24}")
  private int roleCacheTtlHours;

  /**
   * Redis Cache Manager with proper serialization for access management data
   */
  @Bean("accessManagementServiceCacheManager")
  @ConditionalOnProperty(name = "cache.resilient.enabled", havingValue = "false", matchIfMissing = true)
  public CacheManager accessManagementServiceCacheManager(RedisConnectionFactory redisConnectionFactory) {
    // Create ObjectMapper with Java 8 time support and proper typing
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    objectMapper.findAndRegisterModules();
    // Enable default typing to handle polymorphic types properly
    objectMapper.activateDefaultTyping(
        objectMapper.getPolymorphicTypeValidator(),
        ObjectMapper.DefaultTyping.NON_FINAL);

    GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(objectMapper);

    // Long TTL for role data (roles rarely change)
    RedisCacheConfiguration roleCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofHours(roleCacheTtlHours))
        .serializeKeysWith(RedisSerializationContext.SerializationPair
            .fromSerializer(new StringRedisSerializer()))
        .serializeValuesWith(RedisSerializationContext.SerializationPair
            .fromSerializer(jsonSerializer));

    log.info("Configured Redis cache manager for Access Management Service with TTL: {} hours for roles",
        roleCacheTtlHours);

    return RedisCacheManager.builder(redisConnectionFactory)
        .cacheDefaults(roleCacheConfig)
        .withCacheConfiguration("roleIdByNameCache", roleCacheConfig)
        .withCacheConfiguration("roleIdByNameCacheV2", roleCacheConfig)
        .withCacheConfiguration("roleNameByIdCache", roleCacheConfig)
        .withCacheConfiguration("roleNameByIdCacheV2", roleCacheConfig)
        .withCacheConfiguration("roleByNameCache", roleCacheConfig)
        .build();
  }

  /**
   * Redis Template for access management service with proper serialization
   */
  @Bean("accessManagementServiceRedisTemplate")
  public RedisTemplate<String, Object> accessManagementServiceRedisTemplate(RedisConnectionFactory connectionFactory) {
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

    log.info("Configured Redis template for Access Management Service with proper serialization");
    return template;
  }

  /**
   * Cache Redis Template - Required by CacheService in common-libs
   */
  @Bean("cacheRedisTemplate")
  public RedisTemplate<String, Object> cacheRedisTemplate(RedisConnectionFactory connectionFactory) {
    return accessManagementServiceRedisTemplate(connectionFactory);
  }

  /**
   * CacheService bean specifically for access management service
   */
  @Bean("accessManagementCacheService")
  public CacheService accessManagementCacheService(
      @Qualifier("cacheRedisTemplate") RedisTemplate<String, Object> redisTemplate,
      RedisHealthChecker redisHealthChecker) {
    log.info("Creating CacheService for Access Management Service");
    return new CacheService(redisTemplate, redisHealthChecker);
  }
}
