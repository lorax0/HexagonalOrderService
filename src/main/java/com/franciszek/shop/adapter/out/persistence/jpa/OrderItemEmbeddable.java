package com.franciszek.shop.adapter.out.persistence.jpa;

import com.franciszek.shop.domain.model.OrderItem;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public class OrderItemEmbeddable {

    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "unit_price", nullable = false, precision = 14, scale = 2)
    private BigDecimal unitPrice;

    protected OrderItemEmbeddable() {
    }

    static OrderItemEmbeddable fromDomain(OrderItem item) {
        OrderItemEmbeddable entity = new OrderItemEmbeddable();
        entity.productName = item.productName();
        entity.quantity = item.quantity();
        entity.unitPrice = item.unitPrice();
        return entity;
    }

    OrderItem toDomain() {
        return new OrderItem(productName, quantity, unitPrice);
    }
}
