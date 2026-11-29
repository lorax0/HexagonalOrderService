package com.franciszek.shop.application.service;

import com.franciszek.shop.application.port.in.OrderLine;
import com.franciszek.shop.application.port.in.ProductNotFoundException;
import com.franciszek.shop.domain.model.InvalidOrderException;
import com.franciszek.shop.domain.model.OrderItem;
import com.franciszek.shop.domain.model.Product;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

final class OrderLines {

    private final Map<UUID, Integer> quantities;

    private OrderLines(Map<UUID, Integer> quantities) {
        this.quantities = quantities;
    }

    static OrderLines of(List<OrderLine> lines) {
        if (lines == null || lines.isEmpty() || lines.stream().anyMatch(Objects::isNull)) {
            throw new InvalidOrderException("Order must contain at least one valid item.");
        }
        Map<UUID, Integer> quantities = new LinkedHashMap<>();
        for (OrderLine line : lines) {
            if (line.productId() == null || line.quantity() <= 0) {
                throw new InvalidOrderException("Every line needs a product id and a positive quantity.");
            }
            quantities.merge(line.productId(), line.quantity(), OrderLines::add);
        }
        return new OrderLines(quantities);
    }

    private static int add(int a, int b) {
        try {
            return Math.addExact(a, b);
        } catch (ArithmeticException e) {
            throw new InvalidOrderException("Quantity is too large.");
        }
    }

    Collection<UUID> productIds() {
        return quantities.keySet();
    }

    int quantityOf(UUID productId) {
        return quantities.get(productId);
    }

    Map<UUID, Product> index(List<Product> products) {
        Map<UUID, Product> byId = products.stream().collect(Collectors.toMap(Product::id, Function.identity()));
        quantities.keySet().stream()
                .filter(id -> !byId.containsKey(id))
                .findFirst()
                .ifPresent(id -> {
                    throw new ProductNotFoundException(id);
                });
        return byId;
    }

    List<OrderItem> toItems(Map<UUID, Product> productsById) {
        return quantities.entrySet().stream()
                .map(entry -> OrderItem.of(productsById.get(entry.getKey()), entry.getValue()))
                .toList();
    }
}
