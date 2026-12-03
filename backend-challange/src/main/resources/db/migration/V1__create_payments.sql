CREATE TABLE payments (
    id               UUID         PRIMARY KEY,
    order_id         VARCHAR(64)  NOT NULL,
    amount_cents     BIGINT       NOT NULL CHECK (amount_cents > 0),
    currency         VARCHAR(3)   NOT NULL DEFAULT 'BRL',
    method           VARCHAR(20)  NOT NULL,
    status           VARCHAR(20)  NOT NULL,
    description      VARCHAR(255),
    customer_name    VARCHAR(120),
    customer_email   VARCHAR(255),
    gateway_id       VARCHAR(100) UNIQUE,
    pix_code         TEXT,
    failure_reason   VARCHAR(255),
    idempotency_key  VARCHAR(100) UNIQUE,
    request_hash     VARCHAR(64),
    version          BIGINT       NOT NULL DEFAULT 0,
    created_at       TIMESTAMPTZ  NOT NULL,
    updated_at       TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_payments_status     ON payments (status);
CREATE INDEX idx_payments_order_id   ON payments (order_id);
CREATE INDEX idx_payments_created_at ON payments (created_at);
