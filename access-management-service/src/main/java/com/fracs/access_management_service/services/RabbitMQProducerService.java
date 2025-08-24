package com.fracs.access_management_service.services;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fracs.access_management_service.model.dtos.ImportJobMessage;

import lombok.extern.slf4j.Slf4j;

/**
 * Service for sending messages to RabbitMQ
 */
@Service
@Slf4j
public class RabbitMQProducerService {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.import}")
    private String importExchange;

    @Value("${rabbitmq.routing.import}")
    private String importRoutingKey;

    /**
     * Send import job message to the queue
     * 
     * @param message The import job message to send
     */
    public void sendImportJob(ImportJobMessage message) {
        try {
            rabbitTemplate.convertAndSend(importExchange, importRoutingKey, message);
            log.info("Sent import job message to queue: {}", message.getJobId());
        } catch (Exception e) {
            log.error("Error sending import job message: {}", message.getJobId(), e);
            throw new RuntimeException("Failed to send import job message", e);
        }
    }
}
