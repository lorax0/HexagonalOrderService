package com.franciszek.shop.domain.model;

import java.util.UUID;

public class IllegalOrderStateException extends RuntimeException {

    private final OrderStatus currentStatus;
    private final OrderStatus targetStatus;

    public IllegalOrderStateException(UUID orderId, OrderStatus currentStatus, OrderStatus targetStatus) {
        super("Order %s cannot change from %s to %s.".formatted(orderId, currentStatus, targetStatus));
        this.currentStatus = currentStatus;
        this.targetStatus = targetStatus;
    }

    public OrderStatus currentStatus() {
        return currentStatus;
    }

    public OrderStatus targetStatus() {
        return targetStatus;
    }
}
