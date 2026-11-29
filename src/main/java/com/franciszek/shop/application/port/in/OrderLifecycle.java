package com.franciszek.shop.application.port.in;

import com.franciszek.shop.domain.model.Order;

import java.util.UUID;

public interface OrderLifecycle {

    Order pay(UUID orderId);

    Order ship(UUID orderId);

    Order cancel(UUID orderId);
}
