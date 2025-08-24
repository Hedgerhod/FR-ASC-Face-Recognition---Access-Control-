package com.fracs.package_service.configs;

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
import com.fracs.package_service.model.tokens.CancellationTokenData;
import com.fracs.package_service.model.tokens.RenewalTokenData;
import com.fracs.package_service.model.tokens.UpgradeTokenData;

import lombok.extern.slf4j.Slf4j;

/**
 * Enhanced Cache Configuration specifically for Package Service
 * This configuration provides caching at repository layer for package
 * operations
 */
@Configuration
@EnableCaching
@Slf4j
public class PackageServiceCacheConfig {

    @Value("${cache.package.ttl.hours:4}")
    private int packageCacheTtlHours;

    @Value("${cache.customer-package.ttl.hours:1}")
    private int customerPackageCacheTtlHours;

    @Value("${cache.upgrade-quote.ttl.minutes:30}")
    private int upgradeQuoteCacheTtlMinutes;

    /**
     * Redis Cache Manager with proper serialization for package data
     */
    @Bean("packageServiceCacheManager")
    @ConditionalOnProperty(name = "cache.resilient.enabled", havingValue = "false", matchIfMissing = true)
    public CacheManager packageServiceCacheManager(RedisConnectionFactory redisConnectionFactory) {
        // Create ObjectMapper with Java 8 time support and proper typing
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.findAndRegisterModules();
        // Enable default typing to handle polymorphic types properly
        objectMapper.activateDefaultTyping(
                objectMapper.getPolymorphicTypeValidator(),
                ObjectMapper.DefaultTyping.NON_FINAL);

        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(objectMapper);

        // Long TTL for package details (packages rarely change)
        RedisCacheConfiguration packageCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(packageCacheTtlHours))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(jsonSerializer));

        // Medium TTL for customer package details
        RedisCacheConfiguration customerPackageCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(customerPackageCacheTtlHours))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(jsonSerializer));

        // Short TTL for upgrade quotes (dynamic pricing)
        RedisCacheConfiguration upgradeQuoteCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(upgradeQuoteCacheTtlMinutes))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(jsonSerializer));

        log.info(
                "Configured Redis cache manager for Package Service with TTL: {} hours for packages, {} hours for customer packages, {} minutes for upgrade quotes",
                packageCacheTtlHours, customerPackageCacheTtlHours, upgradeQuoteCacheTtlMinutes);

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(packageCacheConfig)
                .withCacheConfiguration("packageDetails", packageCacheConfig)
                .withCacheConfiguration("customerPackageDetails", customerPackageCacheConfig)
                .withCacheConfiguration("upgradeQuotes", upgradeQuoteCacheConfig)
                .withCacheConfiguration("userProfiles", customerPackageCacheConfig)
                .build();
    }

    /**
     * Redis Template for package service with proper serialization
     */
    @Bean("packageServiceRedisTemplate")
    public RedisTemplate<String, Object> packageServiceRedisTemplate(RedisConnectionFactory connectionFactory) {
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

        log.info("Configured Redis template for Package Service with proper serialization");
        return template;
    }

    /**
     * Cache Redis Template - Required by CacheService in common-libs
     */
    @Bean("cacheRedisTemplate")
    public RedisTemplate<String, Object> cacheRedisTemplate(RedisConnectionFactory connectionFactory) {
        return packageServiceRedisTemplate(connectionFactory);
    }

    // Dedicated RedisTemplates for token caches to avoid autowiring ambiguity and
    // ensure consistent serialization

    @Bean("upgradeTokenRedisTemplate")
    public RedisTemplate<String, UpgradeTokenData> upgradeTokenRedisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, UpgradeTokenData> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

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
        return template;
    }

    @Bean("renewalTokenRedisTemplate")
    public RedisTemplate<String, RenewalTokenData> renewalTokenRedisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, RenewalTokenData> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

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
        return template;
    }

    @Bean("cancellationTokenRedisTemplate")
    public RedisTemplate<String, CancellationTokenData> cancellationTokenRedisTemplate(
            RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, CancellationTokenData> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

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
        return template;
    }

    // Expose StringRedisTemplate for simple String mappings (paymentId -> token)
    // Note: Spring Boot already auto-configures a bean named "stringRedisTemplate";
    // this method is not required unless customization is needed.
}
