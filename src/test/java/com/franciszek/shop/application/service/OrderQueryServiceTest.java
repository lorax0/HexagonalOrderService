package com.franciszek.shop.application.service;

import com.franciszek.shop.application.port.PageQuery;
import com.franciszek.shop.application.port.in.OrderNotFoundException;
import com.franciszek.shop.application.port.in.OrderPlacement.NewOrder;
import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.Order;
import com.franciszek.shop.domain.model.Product;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderQueryServiceTest extends ServiceTestFixture {

    private final OrderQueryService orderQueries = new OrderQueryService(orders);

    @Test
    void getsOrderById() {
        Product bread = product("Bread", "5.50", 10);
        Order order = orderPlacement.placeOrder(new NewOrder("John", List.of(line(bread, 1)), DeliveryMethod.COURIER));

        assertThat(orderQueries.getOrder(order.id())).isEqualTo(order);
        assertThat(orderQueries.getOrders(new PageQuery(0, 10)).content()).containsExactly(order);
    }

    @Test
    void unknownOrder() {
        assertThatThrownBy(() -> orderQueries.getOrder(UUID.randomUUID())).isInstanceOf(OrderNotFoundException.class);
    }
}
