package com.franciszek.shop.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record OrderItem(String productName, int quantity, BigDecimal unitPrice) {

    static final int MAX_PRODUCT_NAME_LENGTH = 200;
    private static final BigDecimal MAX_UNIT_PRICE = new BigDecimal("999999999999.99");

    public OrderItem {
        productName = productName == null ? null : productName.strip();
        if (productName == null || productName.isEmpty() || productName.length() > MAX_PRODUCT_NAME_LENGTH) {
            throw new InvalidOrderException(
                    "Product name must be 1 to " + MAX_PRODUCT_NAME_LENGTH + " characters long.");
        }
        if (quantity <= 0) {
            throw new InvalidOrderException("Quantity must be greater than zero.");
        }
        if (unitPrice == null || unitPrice.signum() <= 0 || unitPrice.compareTo(MAX_UNIT_PRICE) > 0
                || !Money.hasAtMostTwoDecimals(unitPrice)) {
            throw new InvalidOrderException(
                    "Unit price must be positive, with up to 12 integer digits and 2 decimal places.");
        }
        unitPrice = Money.normalize(unitPrice);
    }

    public BigDecimal totalPrice() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public static BigDecimal subtotal(List<OrderItem> items) {
        return items.stream()
                .map(OrderItem::totalPrice)
                .reduce(Money.ZERO, BigDecimal::add);
    }
}
