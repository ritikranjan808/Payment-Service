package com.ecommerce.payment.infrastructure.messaging;

import com.ecommerce.payment.application.service.PaymentService;
import com.ecommerce.payment.infrastructure.events.InventoryReservedEvent;
import com.ecommerce.payment.infrastructure.events.OrderCreatedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

/**
 * Payment Event Consumer
 * 
 * Consumes OrderCreated events to process payments.
 * Implements idempotency using Redis.
 */
@Component
public class PaymentEventConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentEventConsumer.class);
    
    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;
    private final RedisTemplate<String, String> redisTemplate;
    
    public PaymentEventConsumer(
            PaymentService paymentService,
            ObjectMapper objectMapper,
            RedisTemplate<String, String> redisTemplate) {
        this.paymentService = paymentService;
        this.objectMapper = objectMapper;
        this.redisTemplate = redisTemplate;
    }
    
    @KafkaListener(topics = "inventory-reserved", groupId = "payment-service")
    public void handleInventoryReserved(String message, Acknowledgment acknowledgment) {
        try {
            InventoryReservedEvent event = objectMapper.readValue(message, InventoryReservedEvent.class);
            
            String idempotencyKey = "payment-inventory-reserved:" + event.orderId();
            if (isProcessed(idempotencyKey)) {
                logger.warn("Duplicate inventory-reserved event for payment processing: order {}", event.orderId());
                acknowledgment.acknowledge();
                return;
            }
            
            // Create a minimal OrderCreatedEvent for payment processing
            // In production, we'd fetch order details from Order Service or include amount in InventoryReservedEvent
            OrderCreatedEvent orderEvent = new OrderCreatedEvent(
                    event.orderId(),
                    null, // userId not needed for payment
                    null, // amount will be fetched or defaulted in service
                    List.of(),
                    "1.0"
            );
            
            paymentService.processPayment(orderEvent);
            markAsProcessed(idempotencyKey);
            acknowledgment.acknowledge();
            
        } catch (Exception e) {
            logger.error("Error processing payment for order", e);
        }
    }
    
    private boolean isProcessed(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    private void markAsProcessed(String key) {
        redisTemplate.opsForValue().set(key, "processed", Duration.ofHours(24));
    }
}
