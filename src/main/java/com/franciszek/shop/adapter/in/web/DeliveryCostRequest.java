package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.domain.model.DeliveryMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record DeliveryCostRequest(
        @NotEmpty(message = "Delivery quote requires at least one item.")
        List<@NotNull(message = "Item must not be null.") @Valid OrderLineRequest> items,

        @NotNull(message = "Delivery method is required.") @Schema(example = "COURIER")
        DeliveryMethod deliveryMethod) {}
