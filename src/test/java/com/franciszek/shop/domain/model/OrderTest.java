package com.franciszek.shop.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");
    private static final List<OrderItem> ITEMS = List.of(
            new OrderItem(UUID.randomUUID(), "Bread", 2, new BigDecimal("5.50")),
            new OrderItem(UUID.randomUUID(), "Milk", 1, new BigDecimal("3.99")));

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
        assertThatThrownBy(() -> Order.place(
                        "John", Arrays.asList((OrderItem) null), DeliveryMethod.COURIER, BigDecimal.ZERO, NOW))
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

    @Test
    void newOrderIsPlaced() {
        assertThat(order().status()).isEqualTo(OrderStatus.PLACED);
    }

    @Test
    void followsTheHappyPath() {
        Order shipped = order().pay().ship();

        assertThat(shipped.status()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void canBeCancelledBeforeShipping() {
        assertThat(order().cancel().status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(order().pay().cancel().status()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void rejectsShippingUnpaidOrder() {
        Order order = order();

        assertThatThrownBy(order::ship)
                .isInstanceOf(IllegalOrderStateException.class)
                .hasMessageContaining("PLACED to SHIPPED")
                .satisfies(ex -> {
                    IllegalOrderStateException e = (IllegalOrderStateException) ex;
                    assertThat(e.currentStatus()).isEqualTo(OrderStatus.PLACED);
                    assertThat(e.targetStatus()).isEqualTo(OrderStatus.SHIPPED);
                });
    }

    @Test
    void rejectsCancellingShippedOrder() {
        Order shipped = order().pay().ship();

        assertThatThrownBy(shipped::cancel).isInstanceOf(IllegalOrderStateException.class);
    }

    @Test
    void statusChangeKeepsEverythingElse() {
        Order order = order();
        Order paid = order.pay();

        assertThat(paid).usingRecursiveComparison().ignoringFields("status").isEqualTo(order);
    }

    private static Order order() {
        return Order.place("John", ITEMS, DeliveryMethod.COURIER, new BigDecimal("15.00"), NOW);
    }

    @Test
    void acceptsCustomerNameOfMaximumLength() {
        String name = "x".repeat(200);

        assertThat(Order.place(name, ITEMS, DeliveryMethod.COURIER, BigDecimal.ZERO, NOW)
                        .customerName())
                .isEqualTo(name);
    }
}
