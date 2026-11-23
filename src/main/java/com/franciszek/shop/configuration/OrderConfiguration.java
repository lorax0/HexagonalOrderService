package com.franciszek.shop.configuration;

import com.franciszek.shop.application.port.in.CalculateDeliveryCostUseCase;
import com.franciszek.shop.application.port.in.GetOrdersUseCase;
import com.franciszek.shop.application.port.in.PlaceOrderUseCase;
import com.franciszek.shop.application.port.out.OrderRepository;
import com.franciszek.shop.application.service.CalculateDeliveryCostService;
import com.franciszek.shop.application.service.GetOrdersService;
import com.franciszek.shop.application.service.PlaceOrderService;
import com.franciszek.shop.domain.policy.DeliveryCostPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class OrderConfiguration {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    DeliveryCostPolicy deliveryCostPolicy() {
        return new DeliveryCostPolicy();
    }

    @Bean
    PlaceOrderUseCase placeOrderUseCase(DeliveryCostPolicy deliveryCostPolicy,
                                        OrderRepository orderRepository, Clock clock) {
        return new PlaceOrderService(deliveryCostPolicy, orderRepository, clock);
    }

    @Bean
    GetOrdersUseCase getOrdersUseCase(OrderRepository orderRepository) {
        return new GetOrdersService(orderRepository);
    }

    @Bean
    CalculateDeliveryCostUseCase calculateDeliveryCostUseCase(DeliveryCostPolicy deliveryCostPolicy) {
        return new CalculateDeliveryCostService(deliveryCostPolicy);
    }
}
