package com.gtmholdings.backend_challange.adapter.out.persistence;

import com.gtmholdings.backend_challange.domain.Customer;
import com.gtmholdings.backend_challange.domain.Money;
import com.gtmholdings.backend_challange.domain.Payment;
import com.gtmholdings.backend_challange.domain.PaymentStatusChange;

/** Converts between the domain model and JPA entities. Money: reais (domain) <-> cents (DB). */
final class PaymentPersistenceMapper {

    private PaymentPersistenceMapper() {
    }

    static PaymentJpaEntity toEntity(Payment payment) {
        PaymentJpaEntity entity = new PaymentJpaEntity();
        entity.setId(payment.getId());
        entity.setOrderId(payment.getOrderId());
        entity.setAmountCents(Money.toCents(payment.getAmount()));
        entity.setCurrency(payment.getCurrency());
        entity.setMethod(payment.getMethod());
        entity.setStatus(payment.getStatus());
        entity.setDescription(payment.getDescription());
        if (payment.getCustomer() != null) {
            entity.setCustomerName(payment.getCustomer().name());
            entity.setCustomerEmail(payment.getCustomer().email());
        }
        entity.setGatewayId(payment.getGatewayId());
        entity.setPixCode(payment.getPixCode());
        entity.setFailureReason(payment.getFailureReason());
        entity.setIdempotencyKey(payment.getIdempotencyKey());
        entity.setRequestHash(payment.getRequestHash());
        entity.setVersion(payment.getVersion());
        entity.setCreatedAt(payment.getCreatedAt());
        entity.setUpdatedAt(payment.getUpdatedAt());
        return entity;
    }

    static Payment toDomain(PaymentJpaEntity entity) {
        Customer customer = entity.getCustomerName() == null && entity.getCustomerEmail() == null
                ? null
                : new Customer(entity.getCustomerName(), entity.getCustomerEmail());

        return Payment.restore()
                .id(entity.getId())
                .orderId(entity.getOrderId())
                .amount(Money.fromCents(entity.getAmountCents()))
                .currency(entity.getCurrency())
                .method(entity.getMethod())
                .status(entity.getStatus())
                .description(entity.getDescription())
                .customer(customer)
                .gatewayId(entity.getGatewayId())
                .pixCode(entity.getPixCode())
                .failureReason(entity.getFailureReason())
                .idempotencyKey(entity.getIdempotencyKey())
                .requestHash(entity.getRequestHash())
                .version(entity.getVersion())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    static PaymentStatusHistoryJpaEntity toEntity(PaymentStatusChange change) {
        PaymentStatusHistoryJpaEntity entity = new PaymentStatusHistoryJpaEntity();
        entity.setPaymentId(change.paymentId());
        entity.setFromStatus(change.from());
        entity.setToStatus(change.to());
        entity.setReason(change.reason());
        entity.setSource(change.source());
        entity.setCreatedAt(change.occurredAt());
        return entity;
    }

    static PaymentStatusChange toDomain(PaymentStatusHistoryJpaEntity entity) {
        return new PaymentStatusChange(entity.getPaymentId(), entity.getFromStatus(), entity.getToStatus(),
                entity.getReason(), entity.getSource(), entity.getCreatedAt());
    }
}
