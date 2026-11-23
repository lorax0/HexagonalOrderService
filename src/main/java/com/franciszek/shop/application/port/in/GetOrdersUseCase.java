package com.franciszek.shop.application.port.in;

import com.franciszek.shop.domain.model.Order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetOrdersUseCase {

    Optional<Order> getOrder(UUID id);

    List<Order> getOrders();
}
