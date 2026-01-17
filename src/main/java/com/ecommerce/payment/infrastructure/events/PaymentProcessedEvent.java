package com.ecommerce.payment.infrastructure.events;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * Payment Processed Event
 */
public record PaymentProcessedEvent(
        @JsonProperty("orderId") Long orderId,
        @JsonProperty("paymentId") String paymentId,
        @JsonProperty("amount") BigDecimal amount,
        @JsonProperty("eventVersion") String eventVersion
) {
    public PaymentProcessedEvent {
        eventVersion = eventVersion != null ? eventVersion : "1.0";
    }
}
