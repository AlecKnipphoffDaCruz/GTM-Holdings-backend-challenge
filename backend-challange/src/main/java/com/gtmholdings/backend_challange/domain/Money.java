package com.gtmholdings.backend_challange.domain;

import java.math.BigDecimal;

/**
 * Converts between reais (BigDecimal, used by the API and the gateway) and cents
 * (long, stored in the database). Never use double for money.
 */
public final class Money {

    private Money() {
    }

    /** Throws ArithmeticException if the amount has more than 2 decimal places. */
    public static long toCents(BigDecimal amount) {
        return amount.movePointRight(2).longValueExact();
    }

    public static BigDecimal fromCents(long cents) {
        return BigDecimal.valueOf(cents, 2);
    }
}
