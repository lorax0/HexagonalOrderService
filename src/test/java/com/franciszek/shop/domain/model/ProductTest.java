package com.franciszek.shop.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    private final Product bread = Product.create(" Bread ", new BigDecimal("5.5"), 10);

    @Test
    void normalizesNameAndPrice() {
        assertThat(bread.name()).isEqualTo("Bread");
        assertThat(bread.unitPrice()).isEqualTo(new BigDecimal("5.50"));
    }

    @Test
    void reserveTakesStock() {
        Product reserved = bread.reserve(4);

        assertThat(reserved.stock()).isEqualTo(6);
        assertThat(reserved.id()).isEqualTo(bread.id());
        assertThat(bread.stock()).isEqualTo(10);
    }

    @Test
    void canReserveEverything() {
        assertThat(bread.reserve(10).stock()).isZero();
    }

    @Test
    void cannotReserveMoreThanInStock() {
        assertThatThrownBy(() -> bread.reserve(11)).isInstanceOfSatisfying(InsufficientStockException.class, ex -> {
            assertThat(ex.productId()).isEqualTo(bread.id());
            assertThat(ex.requested()).isEqualTo(11);
            assertThat(ex.available()).isEqualTo(10);
        });
    }

    @Test
    void releaseAndRestockAddStock() {
        assertThat(bread.release(2).stock()).isEqualTo(12);
        assertThat(bread.restock(5).stock()).isEqualTo(15);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void quantitiesMustBePositive(int quantity) {
        assertThatThrownBy(() -> bread.reserve(quantity)).isInstanceOf(InvalidProductException.class);
        assertThatThrownBy(() -> bread.restock(quantity)).isInstanceOf(InvalidProductException.class);
    }

    @Test
    void stockCannotOverflow() {
        Product full = new Product(UUID.randomUUID(), "A", BigDecimal.ONE, Integer.MAX_VALUE);

        assertThatThrownBy(() -> full.restock(1)).isInstanceOf(InvalidProductException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void rejectsBlankName(String name) {
        assertThatThrownBy(() -> Product.create(name, BigDecimal.ONE, 1)).isInstanceOf(InvalidProductException.class);
    }

    @Test
    void rejectsTooLongName() {
        assertThatThrownBy(() -> Product.create("x".repeat(201), BigDecimal.ONE, 1))
                .isInstanceOf(InvalidProductException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "0.001", "1000000000000.00"})
    void rejectsInvalidPrice(String price) {
        assertThatThrownBy(() -> Product.create("A", new BigDecimal(price), 1))
                .isInstanceOf(InvalidProductException.class);
    }

    @Test
    void rejectsNegativeStock() {
        assertThatThrownBy(() -> Product.create("A", BigDecimal.ONE, -1)).isInstanceOf(InvalidProductException.class);
    }

    @Test
    void acceptsValuesOnTheBoundaries() {
        Product product = Product.create("x".repeat(200), new BigDecimal("999999999999.99"), 0);

        assertThat(product.name()).hasSize(200);
        assertThat(product.unitPrice()).isEqualTo(new BigDecimal("999999999999.99"));
        assertThat(Product.create("A", new BigDecimal("0.01"), 0).stock()).isZero();
    }
}
