package com.fracs.payment_service.configs;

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

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import lombok.extern.slf4j.Slf4j;

/**
 * Enhanced Cache Configuration specifically for Payment Service
 * This configuration provides caching at repository layer to avoid
 * ResponseEntity serialization issues
 */
@Configuration
@EnableCaching
@Slf4j
public class PaymentServiceCacheConfig {

    @Value("${cache.transaction.ttl.hours:1}")
    private int transactionCacheTtlHours;

    @Value("${cache.transactions-list.ttl.minutes:15}")
    private int transactionsListCacheTtlMinutes;

    /**
     * Redis Cache Manager with proper serialization for payment data
     */
    @Bean("paymentServiceCacheManager")
    @ConditionalOnProperty(name = "cache.resilient.enabled", havingValue = "false", matchIfMissing = true)
    public CacheManager paymentServiceCacheManager(RedisConnectionFactory redisConnectionFactory) {
        // Create ObjectMapper with Java 8 time support and proper typing
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.findAndRegisterModules();

        // Configure Jackson to handle circular references and prevent serialization
        // issues
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.NONE);
        objectMapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);

        // Enable default typing to handle polymorphic types properly
        objectMapper.activateDefaultTyping(
                objectMapper.getPolymorphicTypeValidator(),
                ObjectMapper.DefaultTyping.NON_FINAL);

        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(objectMapper);

        // Default cache configuration for payment transactions (shorter TTL due to
        // frequent updates)
        RedisCacheConfiguration transactionCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(transactionCacheTtlHours))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(jsonSerializer));

        // Even shorter TTL for transaction lists (highly dynamic data)
        RedisCacheConfiguration transactionsListCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(transactionsListCacheTtlMinutes))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(jsonSerializer));

        log.info(
                "Configured Redis cache manager for Payment Service with TTL: {} hours for transactions, {} minutes for transaction lists",
                transactionCacheTtlHours, transactionsListCacheTtlMinutes);

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(transactionCacheConfig)
                .withCacheConfiguration("transactionsCache", transactionsListCacheConfig)
                .withCacheConfiguration("paymentTransactionCache", transactionCacheConfig)
                .withCacheConfiguration("paymentTransactionByGatewayIdCache", transactionCacheConfig)
                .withCacheConfiguration("paymentTransactionsByCustomerIdCache", transactionsListCacheConfig)
                .withCacheConfiguration("paymentTransactionsByCustomerPackageIdCache", transactionsListCacheConfig)
                .withCacheConfiguration("pendingPaymentsByCustomerIdCache", transactionsListCacheConfig)
                .build();
    }

    /**
     * Redis Template for payment service with proper serialization
     */
    @Bean("paymentServiceRedisTemplate")
    public RedisTemplate<String, Object> paymentServiceRedisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // Use String serializer for keys
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

        // Use JSON serializer for values with Java 8 time support
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.findAndRegisterModules();

        // Configure Jackson to handle circular references and prevent serialization
        // issues
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.NONE);
        objectMapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);

        objectMapper.activateDefaultTyping(
                objectMapper.getPolymorphicTypeValidator(),
                ObjectMapper.DefaultTyping.NON_FINAL);

        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(objectMapper);
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();

        log.info("Configured Redis template for Payment Service with proper serialization");
        return template;
    }

    /**
     * Cache Redis Template - Required by CacheService in common-libs
     */
    @Bean("cacheRedisTemplate")
    public RedisTemplate<String, Object> cacheRedisTemplate(RedisConnectionFactory connectionFactory) {
        return paymentServiceRedisTemplate(connectionFactory);
    }
}
