package com.fracs.access_management_service.configs;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.RabbitListenerConfigurer;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistrar;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.interceptor.RetryOperationsInterceptor;

@Configuration
public class RabbitMQConfig implements RabbitListenerConfigurer {

    @Value("${rabbitmq.queue.import}")
    private String importQueue;

    @Value("${rabbitmq.queue.import-dlq}")
    private String importDlqQueue;

    @Value("${rabbitmq.exchange.import}")
    private String importExchange;

    @Value("${rabbitmq.routing.import}")
    private String importRoutingKey;

    @Value("${rabbitmq.routing.import-dlq}")
    private String importDlqRoutingKey;

    // ZIP Import Configuration
    @Value("${rabbitmq.queue.zip-import}")
    private String zipImportQueue;

    @Value("${rabbitmq.queue.zip-import-dlq}")
    private String zipImportDlqQueue;

    @Value("${rabbitmq.exchange.zip-import}")
    private String zipImportExchange;

    @Value("${rabbitmq.routing.zip-import}")
    private String zipImportRoutingKey;

    @Value("${rabbitmq.routing.zip-import-dlq}")
    private String zipImportDlqRoutingKey;

    @Value("${rabbitmq.retry.max-attempts:3}")
    private int maxAttempts;

    @Value("${rabbitmq.retry.initial-interval:1000}")
    private int initialInterval;

    @Value("${rabbitmq.retry.multiplier:2.0}")
    private double multiplier;

    @Value("${rabbitmq.retry.max-interval:10000}")
    private int maxInterval;

    @Bean
    public Queue importQueue() {
        return QueueBuilder.durable(importQueue)
                .withArgument("x-dead-letter-exchange", importExchange)
                .withArgument("x-dead-letter-routing-key", importDlqRoutingKey)
                .build();
    }

    @Bean
    public Queue importDlqQueue() {
        return new Queue(importDlqQueue);
    }

    @Bean
    public TopicExchange importExchange() {
        return new TopicExchange(importExchange);
    }

    @Bean
    public Binding importBinding() {
        return BindingBuilder
                .bind(importQueue())
                .to(importExchange())
                .with(importRoutingKey);
    }

    @Bean
    public Binding importDlqBinding() {
        return BindingBuilder
                .bind(importDlqQueue())
                .to(importExchange())
                .with(importDlqRoutingKey);
    }

    // ZIP Import Queue Configuration
    @Bean
    public Queue zipImportQueue() {
        return QueueBuilder.durable(zipImportQueue)
                .withArgument("x-dead-letter-exchange", zipImportExchange)
                .withArgument("x-dead-letter-routing-key", zipImportDlqRoutingKey)
                .build();
    }

    @Bean
    public Queue zipImportDlqQueue() {
        return new Queue(zipImportDlqQueue);
    }

    @Bean
    public TopicExchange zipImportExchange() {
        return new TopicExchange(zipImportExchange);
    }

    @Bean
    public Binding zipImportBinding() {
        return BindingBuilder
                .bind(zipImportQueue())
                .to(zipImportExchange())
                .with(zipImportRoutingKey);
    }

    @Bean
    public Binding zipImportDlqBinding() {
        return BindingBuilder
                .bind(zipImportDlqQueue())
                .to(zipImportExchange())
                .with(zipImportDlqRoutingKey);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RetryOperationsInterceptor retryInterceptor(MessageRecoverer messageRecoverer) {
        return RetryInterceptorBuilder.stateless()
                .maxAttempts(maxAttempts)
                .backOffOptions(initialInterval, multiplier, maxInterval)
                .recoverer(messageRecoverer)
                .build();
    }

    @Bean
    public MessageRecoverer messageRecoverer(RabbitTemplate rabbitTemplate) {
        return new RepublishMessageRecoverer(rabbitTemplate, importExchange, importDlqRoutingKey);
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            RetryOperationsInterceptor retryInterceptor) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());
        factory.setAdviceChain(retryInterceptor);
        return factory;
    }

    @Override
    public void configureRabbitListeners(RabbitListenerEndpointRegistrar registrar) {
        registrar.setContainerFactory(rabbitListenerContainerFactory(null, null));
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jackson2JsonMessageConverter());
        return rabbitTemplate;
    }
}
