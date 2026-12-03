package com.gtmholdings.backend_challange.domain;

import java.util.Set;

/**
 * Payment lifecycle. The allowed transitions live here so the whole state machine
 * is readable in one place (the gateway sandbox does not validate transitions).
 */
public enum PaymentStatus {

    CREATED,
    PENDING,
    APPROVED,
    DECLINED,
    FAILED,
    CANCELLED,
    EXPIRED,
    REFUNDED;

    public Set<PaymentStatus> allowedTransitions() {
        return switch (this) {
            case CREATED -> Set.of(PENDING, APPROVED, DECLINED, FAILED);
            case PENDING -> Set.of(APPROVED, DECLINED, CANCELLED, EXPIRED);
            case APPROVED -> Set.of(REFUNDED);
            case DECLINED, FAILED, CANCELLED, EXPIRED, REFUNDED -> Set.of();
        };
    }

    public boolean canTransitionTo(PaymentStatus target) {
        return allowedTransitions().contains(target);
    }

    public boolean isFinal() {
        return allowedTransitions().isEmpty();
    }
}
