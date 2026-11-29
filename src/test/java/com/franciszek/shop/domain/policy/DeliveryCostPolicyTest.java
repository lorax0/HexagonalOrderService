package com.franciszek.shop.domain.policy;

import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.InvalidOrderException;
import com.franciszek.shop.domain.model.OrderItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeliveryCostPolicyTest {

    private final DeliveryCostPolicy policy = new DeliveryCostPolicy();

    @Test
    void courierCosts15BelowThreshold() {
        assertThat(policy.calculate(items("199.99"), DeliveryMethod.COURIER)).isEqualTo(new BigDecimal("15.00"));
    }

    @Test
    void parcelLockerCosts10BelowThreshold() {
        assertThat(policy.calculate(items("50.00"), DeliveryMethod.PARCEL_LOCKER))
                .isEqualTo(new BigDecimal("10.00"));
    }

    @Test
    void deliveryIsFreeFromThreshold() {
        assertThat(policy.calculate(items("200.00"), DeliveryMethod.COURIER)).isEqualTo(new BigDecimal("0.00"));
    }

    @Test
    void rejectsEmptyItems() {
        assertThatThrownBy(() -> policy.calculate(List.of(), DeliveryMethod.COURIER))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void parcelLockerIsAlsoFreeFromThreshold() {
        assertThat(policy.calculate(items("200.00"), DeliveryMethod.PARCEL_LOCKER))
                .isEqualTo(new BigDecimal("0.00"));
    }

    @Test
    void thresholdUsesSubtotalOfAllItems() {
        List<OrderItem> items = List.of(
                new OrderItem(UUID.randomUUID(), "A", 3, new BigDecimal("50.00")),
                new OrderItem(UUID.randomUUID(), "B", 1, new BigDecimal("50.00")));
        assertThat(policy.calculate(items, DeliveryMethod.COURIER)).isEqualTo(new BigDecimal("0.00"));
    }

    @Test
    void rejectsMissingDeliveryMethod() {
        assertThatThrownBy(() -> policy.calculate(items("10.00"), null)).isInstanceOf(InvalidOrderException.class);
    }

    private static List<OrderItem> items(String unitPrice) {
        return List.of(new OrderItem(UUID.randomUUID(), "Product", 1, new BigDecimal(unitPrice)));
    }
}
