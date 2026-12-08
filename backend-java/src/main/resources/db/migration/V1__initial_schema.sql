-- Consolidated Initial Schema for Rupiksha BBPS
-- Tables: roles, users, user_roles, refresh_tokens, user_services, transactions, bbps_transactions

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(40) NOT NULL UNIQUE
);

INSERT INTO roles (name) VALUES
    ('ADMIN'),
    ('RETAILER'),
    ('DISTRIBUTOR'),
    ('SUPER_DISTRIBUTOR')
ON CONFLICT (name) DO NOTHING;

CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(80) NOT NULL UNIQUE,
    mobile VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS user_roles (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(128) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS user_services (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    service_type VARCHAR(40) NOT NULL,
    is_enabled BOOLEAN NOT NULL DEFAULT true,
    enabled_by VARCHAR(80),
    enabled_at TIMESTAMPTZ,
    disabled_by VARCHAR(80),
    disabled_at TIMESTAMPTZ,
    remarks VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT unique_user_service UNIQUE (user_id, service_type)
);

CREATE INDEX IF NOT EXISTS idx_user_services_user_id ON user_services(user_id);
CREATE INDEX IF NOT EXISTS idx_user_services_type ON user_services(service_type);

CREATE TABLE IF NOT EXISTS transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    service_type VARCHAR(40) NOT NULL,
    amount NUMERIC(18,2) NOT NULL,
    status VARCHAR(16) NOT NULL,
    provider_ref VARCHAR(120),
    idempotency_key VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_transactions_user_id ON transactions(user_id);
CREATE INDEX IF NOT EXISTS idx_transactions_status ON transactions(status);

CREATE TABLE IF NOT EXISTS bbps_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    txn_id UUID REFERENCES transactions(id) ON DELETE RESTRICT,
    idempotency_key VARCHAR(120) NOT NULL UNIQUE,
    request_id VARCHAR(40) NOT NULL UNIQUE,
    merchant_ref_no VARCHAR(64) NOT NULL UNIQUE,
    provider_txn_id VARCHAR(64),
    approval_ref_no VARCHAR(64),
    category VARCHAR(50) NOT NULL DEFAULT 'Mobile Prepaid',
    biller_id VARCHAR(32) NOT NULL,
    biller_name VARCHAR(100) NOT NULL,
    circle VARCHAR(100),
    mobile_number VARCHAR(20) NOT NULL,
    plan_id VARCHAR(64),
    plan_description TEXT,
    consumer_number VARCHAR(100),
    customer_name VARCHAR(150),
    bill_number VARCHAR(100),
    bill_date VARCHAR(30),
    due_date VARCHAR(30),
    bill_period VARCHAR(50),
    fetch_request_id VARCHAR(40),
    convenience_fee NUMERIC(18,2) DEFAULT 0.00,
    customer_params TEXT,
    additional_info TEXT,
    loan_account_number VARCHAR(100),
    borrower_name VARCHAR(150),
    compliance_code VARCHAR(50),
    compliance_reason VARCHAR(255),
    validation_ref_no VARCHAR(64),
    late_payment_fee NUMERIC(18,2) DEFAULT 0.00,
    fixed_charges NUMERIC(18,2) DEFAULT 0.00,
    additional_charges NUMERIC(18,2) DEFAULT 0.00,
    card_last_four VARCHAR(4),
    card_issuer VARCHAR(100),
    minimum_due NUMERIC(18,2) DEFAULT 0.00,
    total_due NUMERIC(18,2) DEFAULT 0.00,
    unbilled_amount NUMERIC(18,2) DEFAULT 0.00,
    statement_date VARCHAR(30),
    vehicle_number VARCHAR(30),
    fastag_tag_id VARCHAR(50),
    chassis_number VARCHAR(50),
    vehicle_type VARCHAR(50),
    agent_code VARCHAR(100),
    collection_ref VARCHAR(100),
    agent_name VARCHAR(150),
    payment_mode VARCHAR(50) DEFAULT 'Cash',
    payment_channel VARCHAR(20) DEFAULT 'AGT',
    amount NUMERIC(18,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'INITIATED',
    wallet_debit_ref VARCHAR(64),
    wallet_refund_ref VARCHAR(64),
    provider_response_code VARCHAR(20),
    provider_message VARCHAR(255),
    raw_response TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    completed_at TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_bbps_user_id ON bbps_transactions(user_id);
CREATE INDEX IF NOT EXISTS idx_bbps_status ON bbps_transactions(status);
CREATE INDEX IF NOT EXISTS idx_bbps_mobile ON bbps_transactions(mobile_number);
CREATE INDEX IF NOT EXISTS idx_bbps_created_at ON bbps_transactions(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_bbps_provider_txn_id ON bbps_transactions(provider_txn_id);
CREATE INDEX IF NOT EXISTS idx_bbps_merchant_ref_no ON bbps_transactions(merchant_ref_no);
CREATE INDEX IF NOT EXISTS idx_bbps_consumer_number ON bbps_transactions(consumer_number);
CREATE INDEX IF NOT EXISTS idx_bbps_category ON bbps_transactions(category);
CREATE INDEX IF NOT EXISTS idx_bbps_biller_id ON bbps_transactions(biller_id);
CREATE INDEX IF NOT EXISTS idx_bbps_loan_account_number ON bbps_transactions(loan_account_number);
CREATE INDEX IF NOT EXISTS idx_bbps_validation_ref_no ON bbps_transactions(validation_ref_no);
CREATE INDEX IF NOT EXISTS idx_bbps_card_last_four ON bbps_transactions(card_last_four) WHERE card_last_four IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_bbps_credit_card_category ON bbps_transactions(category) WHERE category = 'Credit Card';
CREATE INDEX IF NOT EXISTS idx_bbps_vehicle_number ON bbps_transactions(vehicle_number) WHERE vehicle_number IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_bbps_fastag_tag_id ON bbps_transactions(fastag_tag_id) WHERE fastag_tag_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_bbps_fastag_category ON bbps_transactions(category) WHERE category = 'FASTag';
CREATE INDEX IF NOT EXISTS idx_bbps_agent_code ON bbps_transactions(agent_code) WHERE agent_code IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_bbps_collection_ref ON bbps_transactions(collection_ref) WHERE collection_ref IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_bbps_agent_collection_category ON bbps_transactions(category) WHERE category = 'Agent Collection';
