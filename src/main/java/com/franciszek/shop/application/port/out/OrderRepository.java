package com.franciszek.shop.application.port.out;

import com.franciszek.shop.application.port.Page;
import com.franciszek.shop.application.port.PageQuery;
import com.franciszek.shop.domain.model.Order;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(UUID id);

    Optional<Order> findByIdForUpdate(UUID id);

    Page<Order> findAll(PageQuery query);
}
