package com.gtmholdings.backend_challange.application.port.out;

import com.gtmholdings.backend_challange.domain.Payment;
import com.gtmholdings.backend_challange.domain.PaymentStatusChange;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** What the application needs from storage. Implemented by the JPA adapter. */
public interface PaymentRepositoryPort {

    /** Saves the payment and its new status-history entries in one transaction. */
    Payment save(Payment payment, List<PaymentStatusChange> statusChanges);

    Optional<Payment> findById(UUID id);

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    List<PaymentStatusChange> findHistory(UUID paymentId);
}
