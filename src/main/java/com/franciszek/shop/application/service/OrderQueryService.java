package com.franciszek.shop.application.service;

import com.franciszek.shop.application.port.Page;
import com.franciszek.shop.application.port.PageQuery;
import com.franciszek.shop.application.port.in.OrderNotFoundException;
import com.franciszek.shop.application.port.in.OrderQueries;
import com.franciszek.shop.application.port.out.OrderRepository;
import com.franciszek.shop.domain.model.Order;

import java.util.UUID;

public class OrderQueryService implements OrderQueries {

    private final OrderRepository orderRepository;

    public OrderQueryService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Order getOrder(UUID id) {
        return orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Override
    public Page<Order> getOrders(PageQuery query) {
        return orderRepository.findAll(query);
    }
}
