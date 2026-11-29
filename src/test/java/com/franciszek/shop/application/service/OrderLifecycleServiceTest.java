package com.franciszek.shop.application.service;

import com.franciszek.shop.application.port.in.OrderNotFoundException;
import com.franciszek.shop.application.port.in.OrderPlacement.NewOrder;
import com.franciszek.shop.domain.event.OrderEvent.OrderCancelled;
import com.franciszek.shop.domain.event.OrderEvent.OrderPaid;
import com.franciszek.shop.domain.event.OrderEvent.OrderShipped;
import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.IllegalOrderStateException;
import com.franciszek.shop.domain.model.Order;
import com.franciszek.shop.domain.model.OrderStatus;
import com.franciszek.shop.domain.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderLifecycleServiceTest extends ServiceTestFixture {

    private final Product bread = product("Bread", "5.50", 10);
    private final Product milk = product("Milk", "3.99", 5);
    private Order order;

    @BeforeEach
    void placeOrder() {
        order = orderPlacement.placeOrder(
                new NewOrder("John", List.of(line(bread, 3), line(milk, 1)), DeliveryMethod.COURIER));
        events.published.clear();
    }

    @Test
    void paysAndShips() {
        assertThat(orderLifecycle.pay(order.id()).status()).isEqualTo(OrderStatus.PAID);
        assertThat(orderLifecycle.ship(order.id()).status()).isEqualTo(OrderStatus.SHIPPED);

        assertThat(orders.findById(order.id())).map(Order::status).contains(OrderStatus.SHIPPED);
        assertThat(events.published).containsExactly(new OrderPaid(order.id(), NOW), new OrderShipped(order.id(), NOW));
    }

    @Test
    void cancelPutsItemsBackInStock() {
        assertThat(stockOf(bread)).isEqualTo(7);

        Order cancelled = orderLifecycle.cancel(order.id());

        assertThat(cancelled.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(stockOf(bread)).isEqualTo(10);
        assertThat(stockOf(milk)).isEqualTo(5);
        assertThat(events.published).containsExactly(new OrderCancelled(order.id(), NOW));
    }

    @Test
    void notAllowedChangeLeavesOrderAndStockAlone() {
        orderLifecycle.pay(order.id());
        orderLifecycle.ship(order.id());
        events.published.clear();

        assertThatThrownBy(() -> orderLifecycle.cancel(order.id())).isInstanceOf(IllegalOrderStateException.class);
        assertThatThrownBy(() -> orderLifecycle.pay(order.id())).isInstanceOf(IllegalOrderStateException.class);

        assertThat(orders.findById(order.id())).map(Order::status).contains(OrderStatus.SHIPPED);
        assertThat(stockOf(bread)).isEqualTo(7);
        assertThat(events.published).isEmpty();
    }

    @Test
    void cancelledOrderCannotBeCancelledAgain() {
        orderLifecycle.cancel(order.id());

        assertThatThrownBy(() -> orderLifecycle.cancel(order.id())).isInstanceOf(IllegalOrderStateException.class);
        assertThat(stockOf(bread)).isEqualTo(10);
    }

    @Test
    void unknownOrder() {
        UUID unknown = UUID.randomUUID();

        assertThatThrownBy(() -> orderLifecycle.pay(unknown)).isInstanceOf(OrderNotFoundException.class);
        assertThatThrownBy(() -> orderLifecycle.ship(unknown)).isInstanceOf(OrderNotFoundException.class);
        assertThatThrownBy(() -> orderLifecycle.cancel(unknown)).isInstanceOf(OrderNotFoundException.class);
    }
}
