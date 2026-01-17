package com.ecommerce.payment.application.service;

import com.ecommerce.payment.domain.model.Payment;
import com.ecommerce.payment.domain.repository.PaymentRepository;
import com.ecommerce.payment.infrastructure.events.OrderCreatedEvent;
import com.ecommerce.payment.infrastructure.events.PaymentFailedEvent;
import com.ecommerce.payment.infrastructure.events.PaymentProcessedEvent;
import com.ecommerce.payment.infrastructure.messaging.PaymentEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Payment Service
 * 
 * Processes payments for orders.
 * In a real scenario, this would integrate with payment gateways (Stripe, PayPal, etc.).
 */
@Service
public class PaymentService {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    
    private final PaymentRepository paymentRepository;
    private final PaymentEventPublisher eventPublisher;
    
    public PaymentService(PaymentRepository paymentRepository, PaymentEventPublisher eventPublisher) {
        this.paymentRepository = paymentRepository;
        this.eventPublisher = eventPublisher;
    }
    
    /**
     * Processes payment for an order.
     * 
     * In production, this would:
     * 1. Validate payment method
     * 2. Call payment gateway API
     * 3. Handle 3D Secure if needed
     * 4. Store transaction details
     * 
     * For this demo, we simulate payment processing with a 90% success rate.
     */
    @Transactional
    public void processPayment(OrderCreatedEvent event) {
        logger.info("Processing payment for order {}", event.orderId());
        
        // Check if payment already exists
        if (paymentRepository.findByOrderId(event.orderId()).isPresent()) {
            logger.warn("Payment already exists for order {}", event.orderId());
            return;
        }
        
        // In production, fetch order details from Order Service or include in event
        // For now, use a default amount if not provided
        BigDecimal amount = event.totalAmount() != null ? event.totalAmount() : BigDecimal.valueOf(100.00);
        
        Payment payment = new Payment(event.orderId(), amount);
        payment.setStatus(Payment.PaymentStatus.PROCESSING);
        payment = paymentRepository.save(payment);
        
        try {
            // Simulate payment processing
            boolean success = simulatePaymentProcessing(event.orderId(), event.totalAmount());
            
            if (success) {
                String transactionId = UUID.randomUUID().toString();
                payment.setStatus(Payment.PaymentStatus.COMPLETED);
                payment.setTransactionId(transactionId);
                paymentRepository.save(payment);
                
                // Publish success event
                PaymentProcessedEvent processedEvent = new PaymentProcessedEvent(
                        event.orderId(),
                        transactionId,
                        amount,
                        "1.0"
                );
                eventPublisher.publishPaymentProcessed(processedEvent);
                
                logger.info("Payment processed successfully for order {}", event.orderId());
            } else {
                payment.setStatus(Payment.PaymentStatus.FAILED);
                payment.setFailureReason("Payment gateway declined transaction");
                paymentRepository.save(payment);
                
                // Publish failure event
                PaymentFailedEvent failedEvent = new PaymentFailedEvent(
                        event.orderId(),
                        "Payment gateway declined transaction",
                        "1.0"
                );
                eventPublisher.publishPaymentFailed(failedEvent);
                
                logger.warn("Payment failed for order {}", event.orderId());
            }
            
        } catch (Exception e) {
            logger.error("Error processing payment for order {}", event.orderId(), e);
            
            payment.setStatus(Payment.PaymentStatus.FAILED);
            payment.setFailureReason("Payment processing error: " + e.getMessage());
            paymentRepository.save(payment);
            
            PaymentFailedEvent failedEvent = new PaymentFailedEvent(
                    event.orderId(),
                    "Payment processing error: " + e.getMessage(),
                    "1.0"
            );
            eventPublisher.publishPaymentFailed(failedEvent);
        }
    }
    
    /**
     * Simulates payment processing.
     * In production, this would call a real payment gateway.
     */
    private boolean simulatePaymentProcessing(Long orderId, BigDecimal amount) {
        // Simulate network delay
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // 90% success rate for demo purposes
        return Math.random() > 0.1;
    }
}
