package com.franciszek.shop.domain.policy;

import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.InvalidOrderException;
import com.franciszek.shop.domain.model.Money;
import com.franciszek.shop.domain.model.OrderItem;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Courier 15.00, parcel locker 10.00, free for a subtotal of 200.00 or more.
 */
public class DeliveryCostPolicy {

    static final BigDecimal FREE_DELIVERY_THRESHOLD = new BigDecimal("200.00");
    private static final BigDecimal COURIER_COST = new BigDecimal("15.00");
    private static final BigDecimal PARCEL_LOCKER_COST = new BigDecimal("10.00");

    public BigDecimal calculate(List<OrderItem> items, DeliveryMethod deliveryMethod) {
        if (items == null || items.isEmpty() || items.stream().anyMatch(Objects::isNull)) {
            throw new InvalidOrderException("Delivery quote requires at least one valid item.");
        }
        if (deliveryMethod == null) {
            throw new InvalidOrderException("Delivery method is required.");
        }
        if (OrderItem.subtotal(items).compareTo(FREE_DELIVERY_THRESHOLD) >= 0) {
            return Money.ZERO;
        }
        return switch (deliveryMethod) {
            case COURIER -> COURIER_COST;
            case PARCEL_LOCKER -> PARCEL_LOCKER_COST;
        };
    }
}
