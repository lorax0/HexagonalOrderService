package com.franciszek.shop.adapter.out.persistence.jpa;

import com.franciszek.shop.domain.model.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "products")
public class ProductJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "unit_price", nullable = false, precision = 14, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int stock;

    protected ProductJpaEntity() {}

    static ProductJpaEntity fromDomain(Product product) {
        ProductJpaEntity entity = new ProductJpaEntity();
        entity.id = product.id();
        entity.name = product.name();
        entity.unitPrice = product.unitPrice();
        entity.stock = product.stock();
        return entity;
    }

    Product toDomain() {
        return new Product(id, name, unitPrice, stock);
    }
}
