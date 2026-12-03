package com.gtmholdings.backend_challange.domain;

import com.gtmholdings.backend_challange.domain.exception.InvalidStatusTransitionException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentTest {

    private static final Instant NOW = Instant.parse("2026-12-03T13:00:00Z");
    private static final Instant LATER = NOW.plusSeconds(60);

    private Payment newPayment() {
        return Payment.create("order-123", new BigDecimal("39.90"), "E-book",
                new Customer("Fulano", "fulano@email.com"), null, null, NOW);
    }

    @Test
    void createStartsAsCreatedPixInBrl() {
        Payment payment = newPayment();

        assertThat(payment.getId()).isNotNull();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.CREATED);
        assertThat(payment.getMethod()).isEqualTo(PaymentMethod.PIX);
        assertThat(payment.getCurrency()).isEqualTo("BRL");
        assertThat(payment.getVersion()).isNull();
        assertThat(payment.getCreatedAt()).isEqualTo(NOW);
        assertThat(payment.getUpdatedAt()).isEqualTo(NOW);
    }

    @Test
    void createNormalizesAmountToTwoDecimals() {
        Payment payment = Payment.create("o", new BigDecimal("10"), null, null, null, null, NOW);

        assertThat(payment.getAmount()).isEqualByComparingTo("10.00");
        assertThat(payment.getAmount().scale()).isEqualTo(2);
    }

    @Test
    void createRejectsZeroOrNegativeAmount() {
        assertThatThrownBy(() -> Payment.create("o", BigDecimal.ZERO, null, null, null, null, NOW))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Payment.create("o", new BigDecimal("-1.00"), null, null, null, null, NOW))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void createRejectsMoreThanTwoDecimalPlaces() {
        assertThatThrownBy(() -> Payment.create("o", new BigDecimal("1.999"), null, null, null, null, NOW))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void validTransitionUpdatesStatusAndReturnsHistoryEntry() {
        Payment payment = newPayment();

        PaymentStatusChange change = payment.transitionTo(PaymentStatus.PENDING, "sent", StatusChangeSource.API, LATER);

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getUpdatedAt()).isEqualTo(LATER);
        assertThat(change).isEqualTo(new PaymentStatusChange(payment.getId(), PaymentStatus.CREATED,
                PaymentStatus.PENDING, "sent", StatusChangeSource.API, LATER));
    }

    @Test
    void invalidTransitionThrowsAndKeepsState() {
        Payment payment = newPayment();

        assertThatThrownBy(() -> payment.transitionTo(PaymentStatus.REFUNDED, null, StatusChangeSource.API, LATER))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessage("Cannot change payment from CREATED to REFUNDED");

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.CREATED);
        assertThat(payment.getUpdatedAt()).isEqualTo(NOW);
    }

    @Test
    void registerGatewayResponseStoresGatewayData() {
        Payment payment = newPayment();

        PaymentStatusChange change = payment.registerGatewayResponse("payments_abc", "PIX_CODE",
                PaymentStatus.PENDING, LATER);

        assertThat(payment.getGatewayId()).isEqualTo("payments_abc");
        assertThat(payment.getPixCode()).isEqualTo("PIX_CODE");
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(change.source()).isEqualTo(StatusChangeSource.GATEWAY);
    }

    @Test
    void markFailedStoresReason() {
        Payment payment = newPayment();

        payment.markFailed("Gateway timeout", LATER);

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(payment.getFailureReason()).isEqualTo("Gateway timeout");
    }

    @Test
    void markFailedOnFinalPaymentIsRejected() {
        Payment payment = newPayment();
        payment.markFailed("first", LATER);

        assertThatThrownBy(() -> payment.markFailed("second", LATER))
                .isInstanceOf(InvalidStatusTransitionException.class);
        assertThat(payment.getFailureReason()).isEqualTo("first");
    }
}
