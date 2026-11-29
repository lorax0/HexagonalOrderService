package com.franciszek.shop.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record OrderItem(UUID productId, String productName, int quantity, BigDecimal unitPrice) {

    static final int MAX_PRODUCT_NAME_LENGTH = 200;

    public OrderItem {
        Objects.requireNonNull(productId, "Product id is required.");
        productName = productName == null ? null : productName.strip();
        if (productName == null || productName.isEmpty() || productName.length() > MAX_PRODUCT_NAME_LENGTH) {
            throw new InvalidOrderException(
                    "Product name must be 1 to " + MAX_PRODUCT_NAME_LENGTH + " characters long.");
        }
        if (quantity <= 0) {
            throw new InvalidOrderException("Quantity must be greater than zero.");
        }
        if (!Money.isValidUnitPrice(unitPrice)) {
            throw new InvalidOrderException(
                    "Unit price must be positive, with up to 12 integer digits and 2 decimal places.");
        }
        unitPrice = Money.normalize(unitPrice);
    }

    public static OrderItem of(Product product, int quantity) {
        return new OrderItem(product.id(), product.name(), quantity, product.unitPrice());
    }

    public BigDecimal totalPrice() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public static BigDecimal subtotal(List<OrderItem> items) {
        return items.stream().map(OrderItem::totalPrice).reduce(Money.ZERO, BigDecimal::add);
    }
}
