package com.ecommerce.payment.infrastructure.events;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

/**
 * Order Created Event
 */
public record OrderCreatedEvent(
        @JsonProperty("orderId") Long orderId,
        @JsonProperty("userId") Long userId,
        @JsonProperty("totalAmount") BigDecimal totalAmount,
        @JsonProperty("items") List<OrderItemEvent> items,
        @JsonProperty("eventVersion") String eventVersion
) {
    public record OrderItemEvent(
            @JsonProperty("productId") Long productId,
            @JsonProperty("quantity") Integer quantity
    ) {}
}
