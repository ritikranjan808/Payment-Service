package com.ecommerce.payment.infrastructure.events;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Payment Failed Event
 */
public record PaymentFailedEvent(
        @JsonProperty("orderId") Long orderId,
        @JsonProperty("reason") String reason,
        @JsonProperty("eventVersion") String eventVersion
) {
    public PaymentFailedEvent {
        eventVersion = eventVersion != null ? eventVersion : "1.0";
    }
}
