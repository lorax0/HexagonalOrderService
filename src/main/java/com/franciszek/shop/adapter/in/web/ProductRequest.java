package com.franciszek.shop.adapter.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "Product name is required.")
        @Size(max = 200, message = "Product name must be at most 200 characters.")
        @Schema(example = "Bread")
        String name,

        @NotNull(message = "Unit price is required.")
        @DecimalMin(value = "0.01", message = "Unit price must be at least 0.01.")
        @Digits(
                integer = 12,
                fraction = 2,
                message = "Unit price may have up to 12 integer digits and 2 decimal places.")
        @Schema(example = "5.50")
        BigDecimal unitPrice,

        @NotNull(message = "Stock is required.")
        @PositiveOrZero(message = "Stock must not be negative.")
        @Schema(example = "100")
        Integer stock) {}
