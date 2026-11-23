package com.franciszek.shop.adapter.out.persistence;

import com.franciszek.shop.application.port.out.OrderRepository;
import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.Order;
import com.franciszek.shop.domain.model.OrderItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Shared contract of the {@link OrderRepository} port: every adapter must pass the same tests.
 */
public abstract class OrderRepositoryContract {

    protected abstract OrderRepository repository();

    @Test
    void savedOrderCanBeReadBackWithAllItemsInOrder() {
        Order order = order(Instant.parse("2026-01-01T10:00:00Z"),
                new OrderItem("Bread", 2, new BigDecimal("5.50")),
                new OrderItem("Milk", 1, new BigDecimal("3.99")));

        repository().save(order);

        assertThat(repository().findById(order.id())).contains(order);
    }

    @Test
    void unknownIdIsEmpty() {
        assertThat(repository().findById(UUID.randomUUID())).isEmpty();
    }

    @Test
    void findAllReturnsNewestFirst() {
        Order older = order(Instant.parse("2026-01-01T10:00:00Z"), item());
        Order newer = order(Instant.parse("2026-01-02T10:00:00Z"), item());
        repository().save(older);
        repository().save(newer);

        assertThat(repository().findAll()).containsExactly(newer, older);
    }

    @Test
    void ordersWithSameTimestampHaveStableOrder() {
        Instant now = Instant.parse("2026-01-01T10:00:00Z");
        Order a = new Order(UUID.fromString("00000000-0000-0000-0000-000000000001"), "John", List.of(item()),
                DeliveryMethod.COURIER, new BigDecimal("15.00"), now);
        Order b = new Order(UUID.fromString("00000000-0000-0000-0000-000000000002"), "John", List.of(item()),
                DeliveryMethod.COURIER, new BigDecimal("15.00"), now);
        repository().save(a);
        repository().save(b);

        assertThat(repository().findAll()).containsExactly(b, a);
    }

    private static Order order(Instant createdAt, OrderItem... items) {
        return Order.place("John Smith", List.of(items), DeliveryMethod.PARCEL_LOCKER,
                new BigDecimal("10.00"), createdAt);
    }

    private static OrderItem item() {
        return new OrderItem("Product", 1, new BigDecimal("1.00"));
    }
}
