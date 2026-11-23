package com.franciszek.shop.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");
    private static final List<OrderItem> ITEMS = List.of(
            new OrderItem("Bread", 2, new BigDecimal("5.50")),
            new OrderItem("Milk", 1, new BigDecimal("3.99")));

    @Test
    void computesSubtotalAndTotal() {
        Order order = Order.place(" John ", ITEMS, DeliveryMethod.COURIER, new BigDecimal("15"), NOW);

        assertThat(order.id()).isNotNull();
        assertThat(order.customerName()).isEqualTo("John");
        assertThat(order.subtotalPrice()).isEqualTo(new BigDecimal("14.99"));
        assertThat(order.deliveryCost()).isEqualTo(new BigDecimal("15.00"));
        assertThat(order.totalPrice()).isEqualTo(new BigDecimal("29.99"));
    }

    @Test
    void itemsAreDefensivelyCopied() {
        List<OrderItem> items = new ArrayList<>(ITEMS);
        Order order = Order.place("John", items, DeliveryMethod.COURIER, BigDecimal.ZERO, NOW);
        items.clear();

        assertThat(order.items()).hasSize(2);
        assertThatThrownBy(() -> order.items().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void rejectsEmptyOrNullItems() {
        assertThatThrownBy(() -> Order.place("John", List.of(), DeliveryMethod.COURIER, BigDecimal.ZERO, NOW))
                .isInstanceOf(InvalidOrderException.class);
        assertThatThrownBy(() -> Order.place("John", Arrays.asList((OrderItem) null), DeliveryMethod.COURIER,
                BigDecimal.ZERO, NOW))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void rejectsBlankCustomer() {
        assertThatThrownBy(() -> Order.place(" ", ITEMS, DeliveryMethod.COURIER, BigDecimal.ZERO, NOW))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void rejectsInvalidDeliveryCost() {
        assertThatThrownBy(() -> Order.place("John", ITEMS, DeliveryMethod.COURIER, new BigDecimal("-1"), NOW))
                .isInstanceOf(InvalidOrderException.class);
        assertThatThrownBy(() -> Order.place("John", ITEMS, DeliveryMethod.COURIER, new BigDecimal("1.001"), NOW))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void requiresDeliveryMethodAndTimestamp() {
        assertThatThrownBy(() -> Order.place("John", ITEMS, null, BigDecimal.ZERO, NOW))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> Order.place("John", ITEMS, DeliveryMethod.COURIER, BigDecimal.ZERO, null))
                .isInstanceOf(NullPointerException.class);
    }
}
