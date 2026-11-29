package com.franciszek.shop.domain.model;

public enum OrderStatus {
    PLACED,
    PAID,
    SHIPPED,
    CANCELLED;

    public boolean canChangeTo(OrderStatus target) {
        return switch (this) {
            case PLACED -> target == PAID || target == CANCELLED;
            case PAID -> target == SHIPPED || target == CANCELLED;
            case SHIPPED, CANCELLED -> false;
        };
    }
}
