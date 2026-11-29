CREATE TABLE idempotency_keys (
    idempotency_key VARCHAR(100)             PRIMARY KEY,
    request_hash    VARCHAR(64)              NOT NULL,
    order_id        UUID                     NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL
);
