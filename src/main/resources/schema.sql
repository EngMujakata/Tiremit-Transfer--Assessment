-- Main database tables. Foreign keys keep customer/recipient/transfer links valid.
CREATE TABLE IF NOT EXISTS customers (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS recipients (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers(id),
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS transfers (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers(id),
    recipient_id BIGINT NOT NULL REFERENCES recipients(id),
    amount NUMERIC(12,2) NOT NULL CHECK (amount BETWEEN 10 AND 1000),
    fee NUMERIC(12,2) NOT NULL,
    total_amount NUMERIC(12,2) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING','PAID','FAILED','CANCELLED')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- These indexes help common customer history and status/date lookups.
CREATE INDEX IF NOT EXISTS idx_transfers_customer_created
    ON transfers(customer_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_transfers_status_created
    ON transfers(status, created_at);
