package com.franciszek.shop.application.service;

import com.franciszek.shop.application.port.in.OrderLifecycle;
import com.franciszek.shop.application.port.in.OrderNotFoundException;
import com.franciszek.shop.application.port.out.OrderEventPublisher;
import com.franciszek.shop.application.port.out.OrderRepository;
import com.franciszek.shop.application.port.out.ProductRepository;
import com.franciszek.shop.application.port.out.TransactionRunner;
import com.franciszek.shop.domain.event.OrderEvent;
import com.franciszek.shop.domain.event.OrderEvent.OrderCancelled;
import com.franciszek.shop.domain.event.OrderEvent.OrderPaid;
import com.franciszek.shop.domain.event.OrderEvent.OrderShipped;
import com.franciszek.shop.domain.model.Order;
import com.franciszek.shop.domain.model.OrderItem;
import com.franciszek.shop.domain.model.Product;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;

public class OrderLifecycleService implements OrderLifecycle {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final TransactionRunner transactionRunner;
    private final OrderEventPublisher eventPublisher;
    private final Clock clock;

    public OrderLifecycleService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            TransactionRunner transactionRunner,
            OrderEventPublisher eventPublisher,
            Clock clock) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.transactionRunner = transactionRunner;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    public Order pay(UUID orderId) {
        return change(orderId, Order::pay, OrderPaid::new);
    }

    @Override
    public Order ship(UUID orderId) {
        return change(orderId, Order::ship, OrderShipped::new);
    }

    @Override
    public Order cancel(UUID orderId) {
        return change(
                orderId,
                order -> {
                    Order cancelled = order.cancel();
                    releaseStock(cancelled.items());
                    return cancelled;
                },
                OrderCancelled::new);
    }

    private Order change(
            UUID orderId, UnaryOperator<Order> transition, BiFunction<UUID, Instant, OrderEvent> eventFactory) {
        Order changed = transactionRunner.inTransaction(() -> {
            Order order =
                    orderRepository.findByIdForUpdate(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
            return orderRepository.save(transition.apply(order));
        });
        eventPublisher.publish(eventFactory.apply(changed.id(), clock.instant()));
        return changed;
    }

    private void releaseStock(List<OrderItem> items) {
        List<UUID> ids = items.stream().map(OrderItem::productId).toList();
        List<Product> released = productRepository.findAllByIdForUpdate(ids).stream()
                .map(product -> product.release(quantityOf(product.id(), items)))
                .toList();
        productRepository.saveAll(released);
    }

    private static int quantityOf(UUID productId, List<OrderItem> items) {
        return items.stream()
                .filter(item -> item.productId().equals(productId))
                .mapToInt(OrderItem::quantity)
                .sum();
    }
}
