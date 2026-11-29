package com.franciszek.shop.adapter.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RestockRequest(
        @NotNull(message = "Quantity is required.")
        @Positive(message = "Quantity must be greater than zero.")
        @Max(value = 100_000, message = "Quantity must be at most 100000.")
        @Schema(example = "10")
        Integer quantity) {}
