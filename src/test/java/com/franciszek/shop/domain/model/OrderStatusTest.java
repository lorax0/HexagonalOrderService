package com.franciszek.shop.domain.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.EnumSet;
import java.util.Set;

import static com.franciszek.shop.domain.model.OrderStatus.CANCELLED;
import static com.franciszek.shop.domain.model.OrderStatus.PAID;
import static com.franciszek.shop.domain.model.OrderStatus.PLACED;
import static com.franciszek.shop.domain.model.OrderStatus.SHIPPED;
import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void allowsOnlyTheDocumentedTransitions(OrderStatus from) {
        Set<OrderStatus> allowed = switch (from) {
            case PLACED -> EnumSet.of(PAID, CANCELLED);
            case PAID -> EnumSet.of(SHIPPED, CANCELLED);
            case SHIPPED, CANCELLED -> EnumSet.noneOf(OrderStatus.class);
        };

        for (OrderStatus to : OrderStatus.values()) {
            assertThat(from.canChangeTo(to)).as("%s -> %s", from, to).isEqualTo(allowed.contains(to));
        }
    }

    @ParameterizedTest
    @EnumSource(
            value = OrderStatus.class,
            names = {"SHIPPED", "CANCELLED"})
    void finalStatusesCannotChange(OrderStatus status) {
        assertThat(EnumSet.allOf(OrderStatus.class)).noneMatch(status::canChangeTo);
    }

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void noStatusChangesToItself(OrderStatus status) {
        assertThat(status.canChangeTo(status)).isFalse();
    }
}
