package com.gtmholdings.backend_challange.adapter.out.persistence;

import com.gtmholdings.backend_challange.application.port.out.PaymentRepositoryPort;
import com.gtmholdings.backend_challange.domain.Payment;
import com.gtmholdings.backend_challange.domain.PaymentStatusChange;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class PaymentPersistenceAdapter implements PaymentRepositoryPort {

    private final PaymentJpaRepository paymentRepository;
    private final PaymentStatusHistoryJpaRepository historyRepository;

    @Override
    @Transactional
    public Payment save(Payment payment, List<PaymentStatusChange> statusChanges) {
        // saveAndFlush so a stale @Version fails here, inside this transaction.
        PaymentJpaEntity saved = paymentRepository.saveAndFlush(PaymentPersistenceMapper.toEntity(payment));
        statusChanges.stream()
                .map(PaymentPersistenceMapper::toEntity)
                .forEach(historyRepository::save);
        return PaymentPersistenceMapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Payment> findById(UUID id) {
        return paymentRepository.findById(id).map(PaymentPersistenceMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Payment> findByIdempotencyKey(String idempotencyKey) {
        return paymentRepository.findByIdempotencyKey(idempotencyKey).map(PaymentPersistenceMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentStatusChange> findHistory(UUID paymentId) {
        return historyRepository.findByPaymentIdOrderByCreatedAtAscIdAsc(paymentId).stream()
                .map(PaymentPersistenceMapper::toDomain)
                .toList();
    }
}
