package com.franciszek.shop.application.service;

import com.franciszek.shop.application.port.in.CatalogManagement.NewProduct;
import com.franciszek.shop.application.port.in.ProductNotFoundException;
import com.franciszek.shop.domain.model.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductCatalogServiceTest extends ServiceTestFixture {

    private final ProductCatalogService catalog = new ProductCatalogService(products, transactions);

    @Test
    void addsAndListsProducts() {
        Product milk = catalog.addProduct(new NewProduct("Milk", new BigDecimal("3.99"), 5));
        Product bread = catalog.addProduct(new NewProduct("Bread", new BigDecimal("5.50"), 0));

        assertThat(catalog.getProduct(milk.id())).isEqualTo(milk);
        assertThat(catalog.getProducts()).containsExactly(bread, milk);
    }

    @Test
    void restocks() {
        Product bread = catalog.addProduct(new NewProduct("Bread", new BigDecimal("5.50"), 0));

        assertThat(catalog.restock(bread.id(), 7).stock()).isEqualTo(7);
        assertThat(stockOf(bread)).isEqualTo(7);
    }

    @Test
    void unknownProduct() {
        UUID unknown = UUID.randomUUID();

        assertThatThrownBy(() -> catalog.getProduct(unknown)).isInstanceOf(ProductNotFoundException.class);
        assertThatThrownBy(() -> catalog.restock(unknown, 1)).isInstanceOf(ProductNotFoundException.class);
    }
}
