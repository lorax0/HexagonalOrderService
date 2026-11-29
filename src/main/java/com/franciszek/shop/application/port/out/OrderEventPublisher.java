package com.franciszek.shop.application.port.out;

import com.franciszek.shop.domain.event.OrderEvent;

public interface OrderEventPublisher {

    void publish(OrderEvent event);
}
