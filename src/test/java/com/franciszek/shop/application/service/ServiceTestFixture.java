package com.franciszek.shop.application.service;

import com.franciszek.shop.adapter.out.persistence.inmemory.InMemoryIdempotencyRecordRepositoryAdapter;
import com.franciszek.shop.adapter.out.persistence.inmemory.InMemoryOrderRepositoryAdapter;
import com.franciszek.shop.adapter.out.persistence.inmemory.InMemoryProductRepositoryAdapter;
import com.franciszek.shop.adapter.out.persistence.inmemory.InMemoryTransactionRunner;
import com.franciszek.shop.application.port.in.OrderLine;
import com.franciszek.shop.application.port.out.OrderEventPublisher;
import com.franciszek.shop.domain.event.OrderEvent;
import com.franciszek.shop.domain.model.Product;
import com.franciszek.shop.domain.policy.DeliveryCostPolicy;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

abstract class ServiceTestFixture {

    static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

    final InMemoryOrderRepositoryAdapter orders = new InMemoryOrderRepositoryAdapter();
    final InMemoryProductRepositoryAdapter products = new InMemoryProductRepositoryAdapter();
    final InMemoryIdempotencyRecordRepositoryAdapter idempotencyRecords =
            new InMemoryIdempotencyRecordRepositoryAdapter();
    final InMemoryTransactionRunner transactions = new InMemoryTransactionRunner();
    final RecordingEventPublisher events = new RecordingEventPublisher();
    final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

    final OrderPlacementService orderPlacement = new OrderPlacementService(
            new DeliveryCostPolicy(), orders, products, idempotencyRecords, transactions, events, clock);
    final OrderLifecycleService orderLifecycle =
            new OrderLifecycleService(orders, products, transactions, events, clock);

    Product product(String name, String price, int stock) {
        return products.save(Product.create(name, new BigDecimal(price), stock));
    }

    int stockOf(Product product) {
        return products.findById(product.id()).orElseThrow().stock();
    }

    static OrderLine line(Product product, int quantity) {
        return new OrderLine(product.id(), quantity);
    }

    static final class RecordingEventPublisher implements OrderEventPublisher {

        final List<OrderEvent> published = new ArrayList<>();

        @Override
        public void publish(OrderEvent event) {
            published.add(event);
        }
    }
}
