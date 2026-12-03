package com.gtmholdings.backend_challange.adapter.out.persistence;

import com.gtmholdings.backend_challange.TestcontainersConfiguration;
import com.gtmholdings.backend_challange.domain.Customer;
import com.gtmholdings.backend_challange.domain.Payment;
import com.gtmholdings.backend_challange.domain.PaymentStatus;
import com.gtmholdings.backend_challange.domain.PaymentStatusChange;
import com.gtmholdings.backend_challange.domain.StatusChangeSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Runs against a real PostgreSQL (Testcontainers) with the Flyway migrations, so it also
 * proves that the JPA mappings match the schema (ddl-auto=validate).
 * Not transactional, so every save really commits like in production.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({TestcontainersConfiguration.class, PaymentPersistenceAdapter.class})
class PaymentPersistenceAdapterTest {

    private static final Instant NOW = Instant.now().truncatedTo(ChronoUnit.MICROS);

    @Autowired
    private PaymentPersistenceAdapter adapter;

    private Payment newPayment(String idempotencyKey) {
        return Payment.create("order-123", new BigDecimal("39.90"), "E-book",
                new Customer("Fulano", "fulano@email.com"), idempotencyKey, "hash", NOW);
    }

    @Test
    void savesAndLoadsPaymentWithAmountInCents() {
        Payment payment = newPayment(null);

        Payment saved = adapter.save(payment, List.of(payment.initialStatusChange(StatusChangeSource.API)));
        Payment loaded = adapter.findById(payment.getId()).orElseThrow();

        assertThat(saved.getVersion()).isZero();
        assertThat(loaded.getAmount()).isEqualTo(new BigDecimal("39.90"));
        assertThat(loaded.getStatus()).isEqualTo(PaymentStatus.CREATED);
        assertThat(loaded.getCustomer()).isEqualTo(new Customer("Fulano", "fulano@email.com"));
        assertThat(loaded.getCreatedAt()).isEqualTo(NOW);
    }

    @Test
    void updatesStatusAndAppendsHistoryInOrder() {
        Payment payment = newPayment(null);
        adapter.save(payment, List.of(payment.initialStatusChange(StatusChangeSource.API)));

        Payment loaded = adapter.findById(payment.getId()).orElseThrow();
        PaymentStatusChange change = loaded.registerGatewayResponse("payments_" + payment.getId(), "PIX",
                PaymentStatus.PENDING, NOW.plusSeconds(1));
        Payment updated = adapter.save(loaded, List.of(change));

        assertThat(updated.getVersion()).isEqualTo(1L);
        assertThat(adapter.findHistory(payment.getId()))
                .extracting(PaymentStatusChange::from, PaymentStatusChange::to)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(null, PaymentStatus.CREATED),
                        org.assertj.core.groups.Tuple.tuple(PaymentStatus.CREATED, PaymentStatus.PENDING));
    }

    @Test
    void findsByIdempotencyKey() {
        String key = "key-" + System.nanoTime();
        Payment payment = newPayment(key);
        adapter.save(payment, List.of());

        assertThat(adapter.findByIdempotencyKey(key)).get()
                .extracting(Payment::getId).isEqualTo(payment.getId());
        assertThat(adapter.findByIdempotencyKey("missing")).isEmpty();
    }

    @Test
    void staleVersionIsRejected() {
        Payment payment = newPayment(null);
        adapter.save(payment, List.of());

        Payment first = adapter.findById(payment.getId()).orElseThrow();
        Payment second = adapter.findById(payment.getId()).orElseThrow();

        first.transitionTo(PaymentStatus.PENDING, null, StatusChangeSource.API, NOW);
        adapter.save(first, List.of());

        second.transitionTo(PaymentStatus.FAILED, null, StatusChangeSource.API, NOW);
        assertThatThrownBy(() -> adapter.save(second, List.of()))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }
}
