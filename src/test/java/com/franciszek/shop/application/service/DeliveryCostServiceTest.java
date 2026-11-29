package com.franciszek.shop.application.service;

import com.franciszek.shop.application.port.in.OrderLine;
import com.franciszek.shop.application.port.in.ProductNotFoundException;
import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.Product;
import com.franciszek.shop.domain.policy.DeliveryCostPolicy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeliveryCostServiceTest extends ServiceTestFixture {

    private final DeliveryCostService deliveryCost = new DeliveryCostService(new DeliveryCostPolicy(), products);

    @Test
    void usesCatalogPricesAndDoesNotReserve() {
        Product bread = product("Bread", "5.50", 100);

        assertThat(deliveryCost.calculateDeliveryCost(List.of(line(bread, 2)), DeliveryMethod.COURIER))
                .isEqualTo(new BigDecimal("15.00"));
        assertThat(deliveryCost.calculateDeliveryCost(List.of(line(bread, 40)), DeliveryMethod.COURIER))
                .isEqualTo(new BigDecimal("0.00"));
        assertThat(stockOf(bread)).isEqualTo(100);
    }

    @Test
    void unknownProduct() {
        List<OrderLine> lines = List.of(new OrderLine(UUID.randomUUID(), 1));

        assertThatThrownBy(() -> deliveryCost.calculateDeliveryCost(lines, DeliveryMethod.COURIER))
                .isInstanceOf(ProductNotFoundException.class);
    }
}
