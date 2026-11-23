package com.franciszek.shop.adapter.out.persistence.jpa;

import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.Order;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class OrderJpaEntity {

    @Id
    private UUID id;

    @Column(name = "customer_name", nullable = false, length = 200)
    private String customerName;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_method", nullable = false)
    private DeliveryMethod deliveryMethod;

    @Column(name = "delivery_cost", nullable = false, precision = 14, scale = 2)
    private BigDecimal deliveryCost;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @ElementCollection
    @CollectionTable(name = "order_items", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "item_index")
    private List<OrderItemEmbeddable> items = new ArrayList<>();

    protected OrderJpaEntity() {
    }

    static OrderJpaEntity fromDomain(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity();
        entity.id = order.id();
        entity.customerName = order.customerName();
        entity.deliveryMethod = order.deliveryMethod();
        entity.deliveryCost = order.deliveryCost();
        entity.createdAt = order.createdAt();
        order.items().stream().map(OrderItemEmbeddable::fromDomain).forEach(entity.items::add);
        return entity;
    }

    Order toDomain() {
        return new Order(id, customerName,
                items.stream().map(OrderItemEmbeddable::toDomain).toList(), deliveryMethod, deliveryCost, createdAt);
    }
}
