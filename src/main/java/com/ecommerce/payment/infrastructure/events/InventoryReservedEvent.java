package com.ecommerce.payment.infrastructure.events;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Inventory Reserved Event
 */
public record InventoryReservedEvent(
        @JsonProperty("orderId") Long orderId,
        @JsonProperty("reservationId") String reservationId,
        @JsonProperty("eventVersion") String eventVersion
) {}
