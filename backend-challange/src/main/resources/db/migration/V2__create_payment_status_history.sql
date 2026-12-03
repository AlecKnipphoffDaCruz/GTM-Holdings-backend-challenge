CREATE TABLE payment_status_history (
    id           BIGSERIAL    PRIMARY KEY,
    payment_id   UUID         NOT NULL REFERENCES payments (id),
    from_status  VARCHAR(20),
    to_status    VARCHAR(20)  NOT NULL,
    reason       VARCHAR(255),
    source       VARCHAR(20)  NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_payment_status_history_payment_id ON payment_status_history (payment_id, created_at);
