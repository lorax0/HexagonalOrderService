package com.franciszek.shop.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public sealed interface OrderEvent {

    UUID orderId();

    Instant occurredAt();

    record OrderPlaced(UUID orderId, BigDecimal totalPrice, Instant occurredAt) implements OrderEvent {}

    record OrderPaid(UUID orderId, Instant occurredAt) implements OrderEvent {}

    record OrderShipped(UUID orderId, Instant occurredAt) implements OrderEvent {}

    record OrderCancelled(UUID orderId, Instant occurredAt) implements OrderEvent {}
}
