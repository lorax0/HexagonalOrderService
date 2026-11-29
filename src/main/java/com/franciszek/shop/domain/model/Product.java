package com.franciszek.shop.domain.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public record Product(UUID id, String name, BigDecimal unitPrice, int stock) {

    static final int MAX_NAME_LENGTH = 200;

    public Product {
        Objects.requireNonNull(id, "Product id is required.");
        name = name == null ? null : name.strip();
        if (name == null || name.isEmpty() || name.length() > MAX_NAME_LENGTH) {
            throw new InvalidProductException("Product name must be 1 to " + MAX_NAME_LENGTH + " characters long.");
        }
        if (!Money.isValidUnitPrice(unitPrice)) {
            throw new InvalidProductException(
                    "Unit price must be positive, with up to 12 integer digits and 2 decimal places.");
        }
        if (stock < 0) {
            throw new InvalidProductException("Stock must not be negative.");
        }
        unitPrice = Money.normalize(unitPrice);
    }

    public static Product create(String name, BigDecimal unitPrice, int stock) {
        return new Product(UUID.randomUUID(), name, unitPrice, stock);
    }

    public Product reserve(int quantity) {
        requirePositive(quantity);
        if (quantity > stock) {
            throw new InsufficientStockException(id, quantity, stock);
        }
        return withStock(stock - quantity);
    }

    public Product release(int quantity) {
        return restock(quantity);
    }

    public Product restock(int quantity) {
        requirePositive(quantity);
        try {
            return withStock(Math.addExact(stock, quantity));
        } catch (ArithmeticException e) {
            throw new InvalidProductException("Stock is too large.");
        }
    }

    private Product withStock(int newStock) {
        return new Product(id, name, unitPrice, newStock);
    }

    private static void requirePositive(int quantity) {
        if (quantity <= 0) {
            throw new InvalidProductException("Quantity must be greater than zero.");
        }
    }
}
