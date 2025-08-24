package com.fracs.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fracs.models.dtos.ImportJobMessage;

/**
 * RabbitMQ producer for enqueueing import jobs
 */
@Component
public class ImportJobProducer {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.import}")
    private String exchange;

    @Value("${rabbitmq.routing.import}")
    private String routingKey;

    public ImportJobProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Enqueues an import job to be processed asynchronously
     * 
     * @param message The import job message containing file data and job details
     */
    public void enqueueImportJob(ImportJobMessage message) {
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
    }
}
