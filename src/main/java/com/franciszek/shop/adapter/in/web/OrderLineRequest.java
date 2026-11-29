package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.application.port.in.OrderLine;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record OrderLineRequest(
        @NotNull(message = "Product id is required.") @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID productId,

        @NotNull(message = "Quantity is required.")
        @Positive(message = "Quantity must be greater than zero.")
        @Max(value = 1000, message = "Quantity must be at most 1000.")
        @Schema(example = "2")
        Integer quantity) {

    OrderLine toOrderLine() {
        return new OrderLine(productId, quantity);
    }
}
