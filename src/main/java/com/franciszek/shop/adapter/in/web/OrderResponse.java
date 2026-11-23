package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.Order;
import com.franciszek.shop.domain.model.OrderItem;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(UUID id, String customerName, List<Item> items,
                            BigDecimal subtotalPrice, DeliveryMethod deliveryMethod, BigDecimal deliveryCost,
                            BigDecimal totalPrice, Instant createdAt) {

    static OrderResponse fromDomain(Order order) {
        return new OrderResponse(order.id(), order.customerName(),
                order.items().stream().map(Item::fromDomain).toList(),
                order.subtotalPrice(), order.deliveryMethod(), order.deliveryCost(),
                order.totalPrice(), order.createdAt());
    }

    public record Item(String productName, int quantity, BigDecimal unitPrice, BigDecimal totalPrice) {

        static Item fromDomain(OrderItem item) {
            return new Item(item.productName(), item.quantity(), item.unitPrice(), item.totalPrice());
        }
    }
}
