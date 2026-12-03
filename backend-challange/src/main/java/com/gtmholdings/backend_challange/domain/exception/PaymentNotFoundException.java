package com.gtmholdings.backend_challange.domain.exception;

import java.util.UUID;

/** Mapped to HTTP 404 Not Found. */
public class PaymentNotFoundException extends RuntimeException {

    public PaymentNotFoundException(UUID id) {
        super("Payment " + id + " not found");
    }
}
