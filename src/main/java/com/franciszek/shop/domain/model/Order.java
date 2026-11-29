package com.franciszek.shop.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record Order(
        UUID id,
        String customerName,
        List<OrderItem> items,
        DeliveryMethod deliveryMethod,
        BigDecimal deliveryCost,
        OrderStatus status,
        Instant createdAt) {

    static final int MAX_CUSTOMER_NAME_LENGTH = 200;

    public Order {
        Objects.requireNonNull(id, "Order id is required.");
        Objects.requireNonNull(createdAt, "Order timestamp is required.");
        Objects.requireNonNull(deliveryMethod, "Delivery method is required.");
        Objects.requireNonNull(status, "Order status is required.");

        customerName = customerName == null ? null : customerName.strip();
        if (customerName == null || customerName.isEmpty() || customerName.length() > MAX_CUSTOMER_NAME_LENGTH) {
            throw new InvalidOrderException(
                    "Customer name must be 1 to " + MAX_CUSTOMER_NAME_LENGTH + " characters long.");
        }
        if (items == null || items.isEmpty() || items.stream().anyMatch(Objects::isNull)) {
            throw new InvalidOrderException("Order must contain at least one valid item.");
        }
        if (deliveryCost == null || deliveryCost.signum() < 0 || !Money.hasAtMostTwoDecimals(deliveryCost)) {
            throw new InvalidOrderException(
                    "Delivery cost must be a non-negative amount with at most 2 decimal places.");
        }
        items = List.copyOf(items);
        deliveryCost = Money.normalize(deliveryCost);
    }

    public static Order place(
            String customerName,
            List<OrderItem> items,
            DeliveryMethod deliveryMethod,
            BigDecimal deliveryCost,
            Instant createdAt) {
        return new Order(
                UUID.randomUUID(), customerName, items, deliveryMethod, deliveryCost, OrderStatus.PLACED, createdAt);
    }

    public Order pay() {
        return changeStatusTo(OrderStatus.PAID);
    }

    public Order ship() {
        return changeStatusTo(OrderStatus.SHIPPED);
    }

    public Order cancel() {
        return changeStatusTo(OrderStatus.CANCELLED);
    }

    public BigDecimal subtotalPrice() {
        return OrderItem.subtotal(items);
    }

    public BigDecimal totalPrice() {
        return subtotalPrice().add(deliveryCost);
    }

    private Order changeStatusTo(OrderStatus target) {
        if (!status.canChangeTo(target)) {
            throw new IllegalOrderStateException(id, status, target);
        }
        return new Order(id, customerName, items, deliveryMethod, deliveryCost, target, createdAt);
    }
}
