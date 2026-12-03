package com.gtmholdings.backend_challange.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static com.gtmholdings.backend_challange.domain.PaymentStatus.*;
import static org.assertj.core.api.Assertions.assertThat;

/** Covers the whole 8x8 transition matrix against the table in ARQUITETURA.md. */
class PaymentStatusTest {

    private static final Map<PaymentStatus, Set<PaymentStatus>> EXPECTED = Map.of(
            CREATED, Set.of(PENDING, APPROVED, DECLINED, FAILED),
            PENDING, Set.of(APPROVED, DECLINED, CANCELLED, EXPIRED),
            APPROVED, Set.of(REFUNDED),
            DECLINED, Set.of(),
            FAILED, Set.of(),
            CANCELLED, Set.of(),
            EXPIRED, Set.of(),
            REFUNDED, Set.of()
    );

    static Stream<Arguments> allPairs() {
        return Arrays.stream(values())
                .flatMap(from -> Arrays.stream(values()).map(to -> Arguments.of(from, to)));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @MethodSource("allPairs")
    void canTransitionToMatchesTheStateMachine(PaymentStatus from, PaymentStatus to) {
        assertThat(from.canTransitionTo(to)).isEqualTo(EXPECTED.get(from).contains(to));
    }

    @ParameterizedTest
    @EnumSource(PaymentStatus.class)
    void finalStatusesHaveNoTransitions(PaymentStatus status) {
        assertThat(status.isFinal()).isEqualTo(EXPECTED.get(status).isEmpty());
    }
}
