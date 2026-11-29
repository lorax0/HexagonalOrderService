package com.franciszek.shop.configuration;

import com.franciszek.shop.application.port.out.IdempotencyRecordRepository;
import com.franciszek.shop.application.port.out.OrderEventPublisher;
import com.franciszek.shop.application.port.out.OrderRepository;
import com.franciszek.shop.application.port.out.ProductRepository;
import com.franciszek.shop.application.port.out.TransactionRunner;
import com.franciszek.shop.application.service.DeliveryCostService;
import com.franciszek.shop.application.service.OrderLifecycleService;
import com.franciszek.shop.application.service.OrderPlacementService;
import com.franciszek.shop.application.service.OrderQueryService;
import com.franciszek.shop.application.service.ProductCatalogService;
import com.franciszek.shop.domain.policy.DeliveryCostPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
class ServiceConfiguration {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    DeliveryCostPolicy deliveryCostPolicy() {
        return new DeliveryCostPolicy();
    }

    @Bean
    OrderPlacementService orderPlacementService(
            DeliveryCostPolicy deliveryCostPolicy,
            OrderRepository orderRepository,
            ProductRepository productRepository,
            IdempotencyRecordRepository idempotencyRecords,
            TransactionRunner transactionRunner,
            OrderEventPublisher eventPublisher,
            Clock clock) {
        return new OrderPlacementService(
                deliveryCostPolicy,
                orderRepository,
                productRepository,
                idempotencyRecords,
                transactionRunner,
                eventPublisher,
                clock);
    }

    @Bean
    OrderLifecycleService orderLifecycleService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            TransactionRunner transactionRunner,
            OrderEventPublisher eventPublisher,
            Clock clock) {
        return new OrderLifecycleService(orderRepository, productRepository, transactionRunner, eventPublisher, clock);
    }

    @Bean
    OrderQueryService orderQueryService(OrderRepository orderRepository) {
        return new OrderQueryService(orderRepository);
    }

    @Bean
    DeliveryCostService deliveryCostService(
            DeliveryCostPolicy deliveryCostPolicy, ProductRepository productRepository) {
        return new DeliveryCostService(deliveryCostPolicy, productRepository);
    }

    @Bean
    ProductCatalogService productCatalogService(
            ProductRepository productRepository, TransactionRunner transactionRunner) {
        return new ProductCatalogService(productRepository, transactionRunner);
    }
}
