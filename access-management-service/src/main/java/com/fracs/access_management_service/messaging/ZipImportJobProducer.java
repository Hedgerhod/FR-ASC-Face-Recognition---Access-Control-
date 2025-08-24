package com.fracs.access_management_service.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fracs.access_management_service.model.dtos.ZipImportJobMessage;

import lombok.extern.slf4j.Slf4j;

/**
 * RabbitMQ producer for enqueueing ZIP import jobs
 */
@Component
@Slf4j
public class ZipImportJobProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.zip-import}")
    private String zipImportExchange;

    @Value("${rabbitmq.routing.zip-import}")
    private String zipImportRoutingKey;

    /**
     * Enqueues a ZIP import job to be processed asynchronously
     * 
     * @param message The ZIP import job message containing file data and job
     *                details
     */
    public void enqueueZipImportJob(ZipImportJobMessage message) {
        try {
            rabbitTemplate.convertAndSend(zipImportExchange, zipImportRoutingKey, message);
            log.info("Sent ZIP import job message to queue: {}", message.getJobId());
        } catch (Exception e) {
            log.error("Error sending ZIP import job message: {}", message.getJobId(), e);
            throw new RuntimeException("Failed to send ZIP import job message", e);
        }
    }
}
