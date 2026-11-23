package com.franciszek.shop.application.service;

import com.franciszek.shop.adapter.out.persistence.inmemory.InMemoryOrderRepositoryAdapter;
import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.Order;
import com.franciszek.shop.domain.model.OrderItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GetOrdersServiceTest {

    private final InMemoryOrderRepositoryAdapter repository = new InMemoryOrderRepositoryAdapter();
    private final GetOrdersService service = new GetOrdersService(repository);

    @Test
    void delegatesToRepository() {
        Order order = repository.save(Order.place("John", List.of(new OrderItem("A", 1, BigDecimal.TEN)),
                DeliveryMethod.COURIER, new BigDecimal("15.00"), Instant.now()));

        assertThat(service.getOrder(order.id())).contains(order);
        assertThat(service.getOrder(UUID.randomUUID())).isEmpty();
        assertThat(service.getOrders()).containsExactly(order);
    }
}
