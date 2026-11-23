package com.franciszek.shop.application.service;

import com.franciszek.shop.adapter.out.persistence.inmemory.InMemoryOrderRepositoryAdapter;
import com.franciszek.shop.application.port.in.PlaceOrderUseCase.PlaceOrderCommand;
import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.Order;
import com.franciszek.shop.domain.model.OrderItem;
import com.franciszek.shop.domain.policy.DeliveryCostPolicy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PlaceOrderServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

    private final InMemoryOrderRepositoryAdapter repository = new InMemoryOrderRepositoryAdapter();
    private final PlaceOrderService service = new PlaceOrderService(
            new DeliveryCostPolicy(), repository, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void placesOrderWithCalculatedDeliveryCostAndPersistsIt() {
        Order order = service.placeOrder(new PlaceOrderCommand(" John ",
                List.of(new OrderItem("Milk", 2, new BigDecimal("4.50"))), DeliveryMethod.COURIER));

        assertThat(order.customerName()).isEqualTo("John");
        assertThat(order.deliveryCost()).isEqualTo(new BigDecimal("15.00"));
        assertThat(order.totalPrice()).isEqualTo(new BigDecimal("24.00"));
        assertThat(order.createdAt()).isEqualTo(NOW);
        assertThat(repository.findById(order.id())).isPresent();
    }

    @Test
    void freeDeliveryAppliesToOrderFromThreshold() {
        Order order = service.placeOrder(new PlaceOrderCommand("John",
                List.of(new OrderItem("Bike", 1, new BigDecimal("250.00"))), DeliveryMethod.PARCEL_LOCKER));

        assertThat(order.deliveryCost()).isEqualTo(new BigDecimal("0.00"));
        assertThat(order.totalPrice()).isEqualTo(new BigDecimal("250.00"));
    }
}
