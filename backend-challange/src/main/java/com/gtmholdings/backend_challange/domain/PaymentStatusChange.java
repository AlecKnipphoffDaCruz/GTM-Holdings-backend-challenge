package com.gtmholdings.backend_challange.domain;

import java.time.Instant;
import java.util.UUID;

/** One entry of the payment status history. {@code from} is null for the initial status. */
public record PaymentStatusChange(
        UUID paymentId,
        PaymentStatus from,
        PaymentStatus to,
        String reason,
        StatusChangeSource source,
        Instant occurredAt
) {
}
