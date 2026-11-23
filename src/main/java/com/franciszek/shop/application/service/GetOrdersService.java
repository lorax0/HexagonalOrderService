package com.franciszek.shop.application.service;

import com.franciszek.shop.application.port.in.GetOrdersUseCase;
import com.franciszek.shop.application.port.out.OrderRepository;
import com.franciszek.shop.domain.model.Order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class GetOrdersService implements GetOrdersUseCase {

    private final OrderRepository orderRepository;

    public GetOrdersService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Optional<Order> getOrder(UUID id) {
        return orderRepository.findById(id);
    }

    @Override
    public List<Order> getOrders() {
        return orderRepository.findAll();
    }
}
