package com.franciszek.shop.configuration;

import com.franciszek.shop.application.port.in.CatalogManagement;
import com.franciszek.shop.application.port.in.CatalogManagement.NewProduct;
import com.franciszek.shop.application.port.in.ProductQueries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@ConditionalOnBooleanProperty("shop.demo-data.enabled")
class DemoDataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);

    private static final List<NewProduct> PRODUCTS = List.of(
            new NewProduct("Bread", new BigDecimal("5.50"), 100),
            new NewProduct("Milk 1 l", new BigDecimal("3.99"), 50),
            new NewProduct("Coffee beans 1 kg", new BigDecimal("89.00"), 20),
            new NewProduct("Olive oil 0.5 l", new BigDecimal("32.50"), 30),
            new NewProduct("City bike", new BigDecimal("1499.00"), 3));

    private final ProductQueries productQueries;
    private final CatalogManagement catalogManagement;

    DemoDataLoader(ProductQueries productQueries, CatalogManagement catalogManagement) {
        this.productQueries = productQueries;
        this.catalogManagement = catalogManagement;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (productQueries.getProducts().isEmpty()) {
            PRODUCTS.forEach(catalogManagement::addProduct);
            log.info("Added {} demo products to the empty catalog", PRODUCTS.size());
        }
    }
}
