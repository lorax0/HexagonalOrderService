package com.franciszek.shop.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {

    public static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final BigDecimal MAX_UNIT_PRICE = new BigDecimal("999999999999.99");

    private Money() {}

    static boolean hasAtMostTwoDecimals(BigDecimal amount) {
        return amount.stripTrailingZeros().scale() <= 2;
    }

    static boolean isValidUnitPrice(BigDecimal price) {
        return price != null
                && price.signum() > 0
                && price.compareTo(MAX_UNIT_PRICE) <= 0
                && hasAtMostTwoDecimals(price);
    }

    static BigDecimal normalize(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}
