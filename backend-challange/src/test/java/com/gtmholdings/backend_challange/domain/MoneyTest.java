package com.gtmholdings.backend_challange.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void convertsReaisToCents() {
        assertThat(Money.toCents(new BigDecimal("39.90"))).isEqualTo(3990L);
        assertThat(Money.toCents(new BigDecimal("10"))).isEqualTo(1000L);
        assertThat(Money.toCents(new BigDecimal("0.01"))).isEqualTo(1L);
    }

    @Test
    void convertsCentsToReaisWithTwoDecimals() {
        assertThat(Money.fromCents(3990L)).isEqualTo(new BigDecimal("39.90"));
    }

    @Test
    void rejectsFractionOfCent() {
        assertThatThrownBy(() -> Money.toCents(new BigDecimal("1.005")))
                .isInstanceOf(ArithmeticException.class);
    }
}
