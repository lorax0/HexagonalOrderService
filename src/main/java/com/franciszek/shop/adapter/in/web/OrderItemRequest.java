package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.domain.model.OrderItem;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record OrderItemRequest(
        @NotBlank(message = "Product name is required.")
        @Size(max = 200, message = "Product name must be at most 200 characters.")
        String productName,
        @NotNull(message = "Quantity is required.")
        @Positive(message = "Quantity must be greater than zero.")
        Integer quantity,
        @NotNull(message = "Unit price is required.")
        @DecimalMin(value = "0.01", message = "Unit price must be at least 0.01.")
        @Digits(integer = 12, fraction = 2, message = "Unit price may have up to 12 integer digits and 2 decimal places.")
        BigDecimal unitPrice
) {

    OrderItem toDomain() {
        return new OrderItem(productName, quantity, unitPrice);
    }
}
