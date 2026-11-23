package com.franciszek.shop.application.port.in;

import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.OrderItem;

import java.math.BigDecimal;
import java.util.List;

public interface CalculateDeliveryCostUseCase {

    BigDecimal calculateDeliveryCost(List<OrderItem> items, DeliveryMethod deliveryMethod);
}
