package com.gtmholdings.backend_challange.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface PaymentStatusHistoryJpaRepository extends JpaRepository<PaymentStatusHistoryJpaEntity, Long> {

    List<PaymentStatusHistoryJpaEntity> findByPaymentIdOrderByCreatedAtAscIdAsc(UUID paymentId);
}
