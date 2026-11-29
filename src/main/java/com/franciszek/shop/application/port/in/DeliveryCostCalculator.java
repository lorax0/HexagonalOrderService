package com.franciszek.shop.application.port.in;

import com.franciszek.shop.domain.model.DeliveryMethod;

import java.math.BigDecimal;
import java.util.List;

public interface DeliveryCostCalculator {

    BigDecimal calculateDeliveryCost(List<OrderLine> lines, DeliveryMethod deliveryMethod);
}
