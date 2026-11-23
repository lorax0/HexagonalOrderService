package com.franciszek.shop.application.service;

import com.franciszek.shop.application.port.in.PlaceOrderUseCase;
import com.franciszek.shop.application.port.out.OrderRepository;
import com.franciszek.shop.domain.model.Order;
import com.franciszek.shop.domain.policy.DeliveryCostPolicy;

import java.math.BigDecimal;
import java.time.Clock;

public class PlaceOrderService implements PlaceOrderUseCase {

    private final DeliveryCostPolicy deliveryCostPolicy;
    private final OrderRepository orderRepository;
    private final Clock clock;

    public PlaceOrderService(DeliveryCostPolicy deliveryCostPolicy, OrderRepository orderRepository, Clock clock) {
        this.deliveryCostPolicy = deliveryCostPolicy;
        this.orderRepository = orderRepository;
        this.clock = clock;
    }

    @Override
    public Order placeOrder(PlaceOrderCommand command) {
        BigDecimal deliveryCost = deliveryCostPolicy.calculate(command.items(), command.deliveryMethod());
        Order order = Order.place(command.customerName(), command.items(), command.deliveryMethod(),
                deliveryCost, clock.instant());
        return orderRepository.save(order);
    }
}
