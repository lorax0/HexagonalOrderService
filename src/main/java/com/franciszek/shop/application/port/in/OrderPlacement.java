package com.franciszek.shop.application.port.in;

import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.Order;

import java.util.List;

public interface OrderPlacement {

    Order placeOrder(NewOrder newOrder);

    Order placeOrder(NewOrder newOrder, String idempotencyKey);

    record NewOrder(String customerName, List<OrderLine> lines, DeliveryMethod deliveryMethod) {}
}
