package com.franciszek.shop.application.service;

import com.franciszek.shop.application.port.in.CalculateDeliveryCostUseCase;
import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.OrderItem;
import com.franciszek.shop.domain.policy.DeliveryCostPolicy;

import java.math.BigDecimal;
import java.util.List;

public class CalculateDeliveryCostService implements CalculateDeliveryCostUseCase {

    private final DeliveryCostPolicy deliveryCostPolicy;

    public CalculateDeliveryCostService(DeliveryCostPolicy deliveryCostPolicy) {
        this.deliveryCostPolicy = deliveryCostPolicy;
    }

    @Override
    public BigDecimal calculateDeliveryCost(List<OrderItem> items, DeliveryMethod deliveryMethod) {
        return deliveryCostPolicy.calculate(items, deliveryMethod);
    }
}
