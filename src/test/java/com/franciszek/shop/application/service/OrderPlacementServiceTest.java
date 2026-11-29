package com.franciszek.shop.application.service;

import com.franciszek.shop.application.port.PageQuery;
import com.franciszek.shop.application.port.in.OrderLine;
import com.franciszek.shop.application.port.in.OrderPlacement.NewOrder;
import com.franciszek.shop.application.port.in.ProductNotFoundException;
import com.franciszek.shop.domain.event.OrderEvent.OrderPlaced;
import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.InsufficientStockException;
import com.franciszek.shop.domain.model.InvalidOrderException;
import com.franciszek.shop.domain.model.Order;
import com.franciszek.shop.domain.model.OrderItem;
import com.franciszek.shop.domain.model.OrderStatus;
import com.franciszek.shop.domain.model.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

class OrderPlacementServiceTest extends ServiceTestFixture {

    private final Product bread = product("Bread", "5.50", 10);
    private final Product milk = product("Milk", "3.99", 2);

    @Test
    void placesOrderWithCatalogPricesAndReservesStock() {
        Order order = place(" John ", DeliveryMethod.COURIER, line(bread, 2), line(milk, 1));

        assertThat(order.customerName()).isEqualTo("John");
        assertThat(order.status()).isEqualTo(OrderStatus.PLACED);
        assertThat(order.items())
                .extracting(OrderItem::productName, OrderItem::quantity, OrderItem::unitPrice)
                .containsExactly(tuple("Bread", 2, new BigDecimal("5.50")), tuple("Milk", 1, new BigDecimal("3.99")));
        assertThat(order.deliveryCost()).isEqualTo(new BigDecimal("15.00"));
        assertThat(order.totalPrice()).isEqualTo(new BigDecimal("29.99"));
        assertThat(order.createdAt()).isEqualTo(NOW);
        assertThat(orders.findById(order.id())).contains(order);
        assertThat(stockOf(bread)).isEqualTo(8);
        assertThat(stockOf(milk)).isEqualTo(1);
    }

    @Test
    void publishesOrderPlacedEvent() {
        Order order = place("John", DeliveryMethod.COURIER, line(bread, 1));

        assertThat(events.published).containsExactly(new OrderPlaced(order.id(), order.totalPrice(), NOW));
    }

    @Test
    void mergesLinesForTheSameProduct() {
        Order order = place("John", DeliveryMethod.COURIER, line(bread, 1), line(milk, 1), line(bread, 2));

        assertThat(order.items()).extracting(OrderItem::productName).containsExactly("Bread", "Milk");
        assertThat(order.items().getFirst().quantity()).isEqualTo(3);
        assertThat(stockOf(bread)).isEqualTo(7);
    }

    @Test
    void freeDeliveryFromThreshold() {
        Product bike = product("Bike", "250.00", 1);

        Order order = place("John", DeliveryMethod.PARCEL_LOCKER, line(bike, 1));

        assertThat(order.deliveryCost()).isEqualTo(new BigDecimal("0.00"));
    }

    @Test
    void unknownProductChangesNothing() {
        UUID unknown = UUID.randomUUID();

        assertThatThrownBy(() -> place("John", DeliveryMethod.COURIER, line(bread, 1), new OrderLine(unknown, 1)))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining(unknown.toString());
        assertNothingChanged();
    }

    @Test
    void insufficientStockForOneItemReservesNothing() {
        assertThatThrownBy(() -> place("John", DeliveryMethod.COURIER, line(bread, 1), line(milk, 3)))
                .isInstanceOf(InsufficientStockException.class);
        assertNothingChanged();
    }

    @Test
    void invalidOrderReservesNothing() {
        assertThatThrownBy(() -> place(" ", DeliveryMethod.COURIER, line(bread, 1)))
                .isInstanceOf(InvalidOrderException.class);
        assertNothingChanged();
    }

    @Test
    void rejectsEmptyOrInvalidLines() {
        assertThatThrownBy(() -> place("John", DeliveryMethod.COURIER)).isInstanceOf(InvalidOrderException.class);
        assertThatThrownBy(() -> place("John", DeliveryMethod.COURIER, new OrderLine(null, 1)))
                .isInstanceOf(InvalidOrderException.class);
        assertThatThrownBy(() -> place("John", DeliveryMethod.COURIER, line(bread, 0)))
                .isInstanceOf(InvalidOrderException.class);
        assertThatThrownBy(() -> place("John", DeliveryMethod.COURIER, line(bread, Integer.MAX_VALUE), line(bread, 1)))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessage("Quantity is too large.");
    }

    private Order place(String customer, DeliveryMethod method, OrderLine... lines) {
        return orderPlacement.placeOrder(new NewOrder(customer, List.of(lines), method));
    }

    private void assertNothingChanged() {
        assertThat(stockOf(bread)).isEqualTo(10);
        assertThat(stockOf(milk)).isEqualTo(2);
        assertThat(orders.findAll(new PageQuery(0, 10)).content()).isEmpty();
        assertThat(events.published).isEmpty();
    }
}
