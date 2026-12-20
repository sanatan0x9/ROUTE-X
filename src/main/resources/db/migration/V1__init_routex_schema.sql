CREATE TABLE payment_providers (
    id UUID PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    display_name VARCHAR(100) NOT NULL,
    endpoint_url VARCHAR(300) NOT NULL,
    weight INT NOT NULL DEFAULT 10 CHECK (weight >= 0),
    base_latency_ms INT NOT NULL DEFAULT 50,
    simulated_success_rate DOUBLE PRECISION NOT NULL DEFAULT 0.98,
    health_status VARCHAR(20) NOT NULL DEFAULT 'UP',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE routing_transactions (
    id UUID PRIMARY KEY,
    idempotency_key VARCHAR(128) NOT NULL UNIQUE,
    amount NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
    currency VARCHAR(3) NOT NULL DEFAULT 'INR',
    payment_method VARCHAR(30) NOT NULL,
    strategy_used VARCHAR(30) NOT NULL,
    selected_provider_code VARCHAR(40),
    status VARCHAR(20) NOT NULL,
    total_attempts INT NOT NULL DEFAULT 0,
    routing_overhead_ms DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    provider_reference VARCHAR(120),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE provider_attempts (
    id UUID PRIMARY KEY,
    transaction_id UUID NOT NULL REFERENCES routing_transactions(id),
    provider_code VARCHAR(40) NOT NULL,
    attempt_number INT NOT NULL,
    success BOOLEAN NOT NULL,
    latency_ms BIGINT NOT NULL,
    error_message VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_provider_attempts_tx_id ON provider_attempts(transaction_id);

CREATE TABLE routing_rules (
    id UUID PRIMARY KEY,
    rule_name VARCHAR(100) NOT NULL UNIQUE,
    payment_method VARCHAR(30),
    strategy VARCHAR(30) NOT NULL,
    priority INT NOT NULL DEFAULT 100,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE idempotency_keys (
    idempotency_key VARCHAR(128) PRIMARY KEY,
    request_hash VARCHAR(64) NOT NULL,
    response_body TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Seed default Indian payment providers
INSERT INTO payment_providers (id, code, display_name, endpoint_url, weight, base_latency_ms, simulated_success_rate, health_status, enabled)
VALUES
    ('11111111-1111-1111-1111-111111111111', 'RAZORPAY', 'Razorpay', 'https://api.razorpay.com/v1', 50, 45, 0.99, 'UP', TRUE),
    ('22222222-2222-2222-2222-222222222222', 'CASHFREE', 'Cashfree Payments', 'https://api.cashfree.com/pg', 30, 60, 0.97, 'UP', TRUE),
    ('33333333-3333-3333-3333-333333333333', 'PAYU', 'PayU India', 'https://secure.payu.in', 20, 75, 0.95, 'UP', TRUE);
