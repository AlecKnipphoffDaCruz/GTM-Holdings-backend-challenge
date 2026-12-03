package com.gtmholdings.backend_challange.domain;

import com.gtmholdings.backend_challange.domain.exception.InvalidStatusTransitionException;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Payment aggregate. Pure Java: no Spring or JPA, so the rules are unit-testable.
 * <p>
 * New payments are built with {@link #create}; payments loaded from the database are
 * rebuilt with {@code Payment.restore()...build()} (no rules applied, the data is already valid).
 * Status only changes through {@link #transitionTo}, which enforces the state machine.
 */
@Getter
public class Payment {

    public static final String DEFAULT_CURRENCY = "BRL";

    private final UUID id;
    private final String orderId;
    private final BigDecimal amount;
    private final String currency;
    private final PaymentMethod method;
    private PaymentStatus status;
    private final String description;
    private final Customer customer;
    private String gatewayId;
    private String pixCode;
    private String failureReason;
    private final String idempotencyKey;
    private final String requestHash;
    /** Optimistic locking version; null while the payment was never saved. */
    private final Long version;
    private final Instant createdAt;
    private Instant updatedAt;

    @Builder(builderMethodName = "restore")
    private Payment(UUID id, String orderId, BigDecimal amount, String currency, PaymentMethod method,
                    PaymentStatus status, String description, Customer customer, String gatewayId,
                    String pixCode, String failureReason, String idempotencyKey, String requestHash,
                    Long version, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.method = method;
        this.status = status;
        this.description = description;
        this.customer = customer;
        this.gatewayId = gatewayId;
        this.pixCode = pixCode;
        this.failureReason = failureReason;
        this.idempotencyKey = idempotencyKey;
        this.requestHash = requestHash;
        this.version = version;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Creates a new Pix payment in status CREATED (gateway not called yet). */
    public static Payment create(String orderId, BigDecimal amount, String description, Customer customer,
                                 String idempotencyKey, String requestHash, Instant now) {
        Objects.requireNonNull(orderId, "orderId is required");
        Objects.requireNonNull(amount, "amount is required");
        Objects.requireNonNull(now, "now is required");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("amount must have at most 2 decimal places");
        }

        return new Payment(UUID.randomUUID(), orderId, amount.setScale(2), DEFAULT_CURRENCY, PaymentMethod.PIX,
                PaymentStatus.CREATED, description, customer, null, null, null,
                idempotencyKey, requestHash, null, now, now);
    }

    /** History entry for the initial CREATED status. */
    public PaymentStatusChange initialStatusChange(StatusChangeSource source) {
        return new PaymentStatusChange(id, null, status, null, source, createdAt);
    }

    /**
     * Moves the payment to {@code target} if the state machine allows it.
     *
     * @return the history entry to be persisted
     * @throws InvalidStatusTransitionException if the transition is not allowed
     */
    public PaymentStatusChange transitionTo(PaymentStatus target, String reason,
                                            StatusChangeSource source, Instant now) {
        if (!status.canTransitionTo(target)) {
            throw new InvalidStatusTransitionException(status, target);
        }
        PaymentStatus previous = status;
        status = target;
        updatedAt = now;
        return new PaymentStatusChange(id, previous, target, reason, source, now);
    }

    /** Gateway accepted the payment: store its id and Pix code, then apply the returned status. */
    public PaymentStatusChange registerGatewayResponse(String gatewayId, String pixCode,
                                                       PaymentStatus gatewayStatus, Instant now) {
        PaymentStatusChange change = transitionTo(gatewayStatus, "Gateway response", StatusChangeSource.GATEWAY, now);
        this.gatewayId = gatewayId;
        this.pixCode = pixCode;
        return change;
    }

    /** Gateway call failed: payment ends as FAILED with the reason. */
    public PaymentStatusChange markFailed(String reason, Instant now) {
        PaymentStatusChange change = transitionTo(PaymentStatus.FAILED, reason, StatusChangeSource.GATEWAY, now);
        this.failureReason = reason;
        return change;
    }
}
