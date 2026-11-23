package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.domain.model.DeliveryMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateOrderRequest(
        @NotBlank(message = "Customer name is required.")
        @Size(max = 200, message = "Customer name must be at most 200 characters.")
        String customerName,
        @NotEmpty(message = "Order must contain at least one item.")
        List<@NotNull(message = "Item must not be null.") @Valid OrderItemRequest> items,
        @NotNull(message = "Delivery method is required.")
        DeliveryMethod deliveryMethod
) {
}
