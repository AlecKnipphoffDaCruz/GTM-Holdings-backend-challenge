package com.gtmholdings.backend_challange.domain.exception;

import com.gtmholdings.backend_challange.domain.PaymentStatus;

/** Mapped to HTTP 409 Conflict. */
public class InvalidStatusTransitionException extends RuntimeException {

    private final PaymentStatus from;
    private final PaymentStatus to;

    public InvalidStatusTransitionException(PaymentStatus from, PaymentStatus to) {
        super("Cannot change payment from " + from + " to " + to);
        this.from = from;
        this.to = to;
    }

    public PaymentStatus getFrom() {
        return from;
    }

    public PaymentStatus getTo() {
        return to;
    }
}
