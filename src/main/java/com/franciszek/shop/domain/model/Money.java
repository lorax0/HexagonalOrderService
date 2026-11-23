package com.franciszek.shop.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Helpers for money amounts, which are always kept at a scale of 2.
 */
public final class Money {

    public static final BigDecimal ZERO = new BigDecimal("0.00");

    private Money() {
    }

    static boolean hasAtMostTwoDecimals(BigDecimal amount) {
        return amount.stripTrailingZeros().scale() <= 2;
    }

    static BigDecimal normalize(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}
