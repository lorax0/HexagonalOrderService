package com.franciszek.shop.application.service;

import com.franciszek.shop.application.port.in.DeliveryCostCalculator;
import com.franciszek.shop.application.port.in.OrderLine;
import com.franciszek.shop.application.port.out.ProductRepository;
import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.policy.DeliveryCostPolicy;

import java.math.BigDecimal;
import java.util.List;

public class DeliveryCostService implements DeliveryCostCalculator {

    private final DeliveryCostPolicy deliveryCostPolicy;
    private final ProductRepository productRepository;

    public DeliveryCostService(DeliveryCostPolicy deliveryCostPolicy, ProductRepository productRepository) {
        this.deliveryCostPolicy = deliveryCostPolicy;
        this.productRepository = productRepository;
    }

    @Override
    public BigDecimal calculateDeliveryCost(List<OrderLine> orderLines, DeliveryMethod deliveryMethod) {
        OrderLines lines = OrderLines.of(orderLines);
        var products = lines.index(productRepository.findAllById(lines.productIds()));
        return deliveryCostPolicy.calculate(lines.toItems(products), deliveryMethod);
    }
}
