package com.franciszek.shop.application.port.in;

import com.franciszek.shop.domain.model.Product;

import java.math.BigDecimal;
import java.util.UUID;

public interface CatalogManagement {

    Product addProduct(NewProduct command);

    Product restock(UUID productId, int quantity);

    record NewProduct(String name, BigDecimal unitPrice, int stock) {}
}
