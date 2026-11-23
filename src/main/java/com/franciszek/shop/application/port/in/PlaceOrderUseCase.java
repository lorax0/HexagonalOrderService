package com.franciszek.shop.application.port.in;

import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.Order;
import com.franciszek.shop.domain.model.OrderItem;

import java.util.List;

public interface PlaceOrderUseCase {

    Order placeOrder(PlaceOrderCommand command);

    record PlaceOrderCommand(String customerName, List<OrderItem> items, DeliveryMethod deliveryMethod) {
    }
}
