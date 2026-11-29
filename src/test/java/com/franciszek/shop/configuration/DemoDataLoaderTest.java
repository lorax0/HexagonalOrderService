package com.franciszek.shop.configuration;

import com.franciszek.shop.adapter.out.persistence.inmemory.InMemoryProductRepositoryAdapter;
import com.franciszek.shop.adapter.out.persistence.inmemory.InMemoryTransactionRunner;
import com.franciszek.shop.application.service.ProductCatalogService;
import com.franciszek.shop.domain.model.Product;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class DemoDataLoaderTest {

    private final InMemoryProductRepositoryAdapter products = new InMemoryProductRepositoryAdapter();
    private final ProductCatalogService catalog = new ProductCatalogService(products, new InMemoryTransactionRunner());
    private final DemoDataLoader loader = new DemoDataLoader(catalog, catalog);

    @Test
    void fillsEmptyCatalog() {
        loader.run(new DefaultApplicationArguments());

        assertThat(products.findAll())
                .extracting(Product::name)
                .containsExactly("Bread", "City bike", "Coffee beans 1 kg", "Milk 1 l", "Olive oil 0.5 l");
    }

    @Test
    void leavesExistingCatalogAlone() {
        products.save(Product.create("Tea", new BigDecimal("12.00"), 5));

        loader.run(new DefaultApplicationArguments());

        assertThat(products.findAll()).extracting(Product::name).containsExactly("Tea");
    }
}
