package com.franciszek.shop.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderItemTest {

    @Test
    void normalizesNameAndPriceScale() {
        OrderItem item = new OrderItem("  Bread ", 3, new BigDecimal("5.5"));

        assertThat(item.productName()).isEqualTo("Bread");
        assertThat(item.unitPrice()).isEqualTo(new BigDecimal("5.50"));
        assertThat(item.totalPrice()).isEqualTo(new BigDecimal("16.50"));
    }

    @Test
    void subtotalSumsAllItems() {
        List<OrderItem> items = List.of(
                new OrderItem("A", 2, new BigDecimal("1.25")),
                new OrderItem("B", 1, new BigDecimal("10.00")));

        assertThat(OrderItem.subtotal(items)).isEqualTo(new BigDecimal("12.50"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsBlankName(String name) {
        assertThatThrownBy(() -> new OrderItem(name, 1, BigDecimal.ONE)).isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void rejectsTooLongName() {
        assertThatThrownBy(() -> new OrderItem("x".repeat(201), 1, BigDecimal.ONE))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void nameLengthIsCheckedAfterTrimming() {
        String name = "x".repeat(200);

        assertThat(new OrderItem("  " + name + "  ", 1, BigDecimal.ONE).productName()).isEqualTo(name);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositiveQuantity(int quantity) {
        assertThatThrownBy(() -> new OrderItem("A", quantity, BigDecimal.ONE))
                .isInstanceOf(InvalidOrderException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1.00", "0.001", "1000000000000.00"})
    void rejectsInvalidPrice(String price) {
        assertThatThrownBy(() -> new OrderItem("A", 1, new BigDecimal(price)))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void acceptsTrailingZerosBeyondTwoDecimals() {
        assertThat(new OrderItem("A", 1, new BigDecimal("2.500")).unitPrice()).isEqualTo(new BigDecimal("2.50"));
    }
}
