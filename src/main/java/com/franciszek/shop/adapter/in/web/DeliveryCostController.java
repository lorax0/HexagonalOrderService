package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.application.port.in.CalculateDeliveryCostUseCase;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
public class DeliveryCostController {

    private final CalculateDeliveryCostUseCase calculateDeliveryCostUseCase;

    public DeliveryCostController(CalculateDeliveryCostUseCase calculateDeliveryCostUseCase) {
        this.calculateDeliveryCostUseCase = calculateDeliveryCostUseCase;
    }

    @PostMapping("/api/delivery-cost")
    public BigDecimal calculateDeliveryCost(@Valid @RequestBody DeliveryCostRequest request) {
        return calculateDeliveryCostUseCase.calculateDeliveryCost(
                request.items().stream().map(OrderItemRequest::toDomain).toList(), request.deliveryMethod());
    }
}
