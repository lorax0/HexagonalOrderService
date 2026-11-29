package com.franciszek.shop.adapter.out.events;

import com.franciszek.shop.application.port.out.OrderEventPublisher;
import com.franciszek.shop.domain.event.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingOrderEventPublisher implements OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LoggingOrderEventPublisher.class);

    @Override
    public void publish(OrderEvent event) {
        log.info("{}", event);
    }
}
