package com.ecommerce.payment.infrastructure.messaging;

import com.ecommerce.payment.infrastructure.events.PaymentFailedEvent;
import com.ecommerce.payment.infrastructure.events.PaymentProcessedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Payment Event Publisher
 */
@Component
public class PaymentEventPublisher {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentEventPublisher.class);
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    public PaymentEventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }
    
    public void publishPaymentProcessed(PaymentProcessedEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send("payment-processed", event.orderId().toString(), payload);
            logger.info("Published payment-processed event for order {}", event.orderId());
        } catch (Exception e) {
            logger.error("Failed to publish payment-processed event", e);
            throw new RuntimeException("Failed to publish event", e);
        }
    }
    
    public void publishPaymentFailed(PaymentFailedEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send("payment-failed", event.orderId().toString(), payload);
            logger.info("Published payment-failed event for order {}", event.orderId());
        } catch (Exception e) {
            logger.error("Failed to publish payment-failed event", e);
            throw new RuntimeException("Failed to publish event", e);
        }
    }
}
