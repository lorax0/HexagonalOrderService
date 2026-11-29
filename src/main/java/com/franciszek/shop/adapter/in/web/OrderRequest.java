package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.domain.model.DeliveryMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrderRequest(
        @NotBlank(message = "Customer name is required.")
        @Size(max = 200, message = "Customer name must be at most 200 characters.")
        @Schema(example = "John Smith")
        String customerName,

        @NotEmpty(message = "Order must contain at least one item.")
        List<@NotNull(message = "Item must not be null.") @Valid OrderLineRequest> items,

        @NotNull(message = "Delivery method is required.") @Schema(example = "PARCEL_LOCKER")
        DeliveryMethod deliveryMethod) {}
