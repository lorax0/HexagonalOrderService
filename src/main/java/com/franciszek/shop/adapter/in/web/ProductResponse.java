package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.domain.model.Product;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(UUID id, String name, BigDecimal unitPrice, int stock) {

    static ProductResponse fromDomain(Product product) {
        return new ProductResponse(product.id(), product.name(), product.unitPrice(), product.stock());
    }
}
