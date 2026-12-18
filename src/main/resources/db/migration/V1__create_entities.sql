CREATE TABLE app_users (
    id UUID PRIMARY KEY,
    google_subject VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(60) NOT NULL,
    name VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL
);

CREATE TABLE households (
    id UUID PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    currency_code VARCHAR(3) NOT NULL,
    timezone VARCHAR(50) NOT NULL
);

CREATE TABLE household_members (
    id UUID PRIMARY KEY,
    household_id UUID NOT NULL,
    user_id UUID NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    joined_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,

    CONSTRAINT fk_household_member_household FOREIGN KEY (household_id) REFERENCES households(id),

    CONSTRAINT fk_household_member_user FOREIGN KEY (user_id) REFERENCES app_users(id),

    CONSTRAINT uk_household_member_user UNIQUE (household_id, user_id)
);

CREATE INDEX idx_household_members_user ON household_members (user_id);

CREATE TABLE financial_institutions (
    id UUID PRIMARY KEY,
    provider VARCHAR(60) NOT NULL,
    provider_connector_id VARCHAR(100) NOT NULL,
    name VARCHAR(50) NOT NULL,
    logo_url VARCHAR(150) NOT NULL,
    country_code VARCHAR(50) NOT NULL,

    CONSTRAINT uk_institution_provider_connector UNIQUE (provider, provider_connector_id)
);

CREATE TABLE financial_accounts (
    id UUID PRIMARY KEY,
    household_member_id UUID NOT NULL,
    financial_institution_id UUID NOT NULL,
    name VARCHAR(50) NOT NULL,
    type VARCHAR(30) NOT NULL,
    currency_code VARCHAR(3) NOT NULL,
    provider_account_id VARCHAR(100) NOT NULL,
    masked_number VARCHAR(120) NOT NULL,
    current_balance NUMERIC(19,2) NOT NULL,
    balance_updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    provider VARCHAR(50) NOT NULL,
    external_item_id VARCHAR(120),
    status VARCHAR(30),
    consent_expires_at TIMESTAMP WITH TIME ZONE,
    last_successful_sync_at TIMESTAMP WITH TIME ZONE,

    CONSTRAINT fk_financial_account_member FOREIGN KEY (household_member_id) REFERENCES household_members (id),
    CONSTRAINT fk_financial_account_institution FOREIGN KEY (financial_institution_id) REFERENCES financial_institutions (id),
    CONSTRAINT uk_financial_account_provider_id UNIQUE (provider, provider_account_id)
);

CREATE INDEX idx_financial_accounts_member ON financial_accounts (household_member_id);

CREATE INDEX idx_financial_accounts_external_item ON financial_accounts (provider, external_item_id);

CREATE TABLE account_balances (
    id UUID PRIMARY KEY,
    financial_account_id UUID NOT NULL,
    available_balance NUMERIC(19,2) NOT NULL,
    current_balance NUMERIC(19,2) NOT NULL,
    recorded_at TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT fk_account_balance_account FOREIGN KEY (financial_account_id) REFERENCES financial_accounts(id)
);

CREATE INDEX idx_account_balances_account_recorded ON account_balances (financial_account_id, recorded_at DESC);

CREATE TABLE installment_plans (
    id UUID PRIMARY KEY,
    household_id UUID NOT NULL,
    description VARCHAR(255) NOT NULL,
    total_amount NUMERIC(19, 2) NOT NULL,
    installment_amount NUMERIC(19, 2) NOT NULL,
    total_installments INTEGER NOT NULL,
    purchase_date DATE NOT NULL,
    currency_code VARCHAR(3) NOT NULL,
    status VARCHAR(255) NOT NULL,

    CONSTRAINT fk_installment_plan_household FOREIGN KEY (household_id) REFERENCES households (id),
    CONSTRAINT chk_installment_total CHECK (total_installments > 0),
    CONSTRAINT chk_installment_amount CHECK (total_amount > 0 AND installment_amount > 0)
);

CREATE INDEX idx_installment_plans_household ON installment_plans (household_id);

CREATE TABLE financial_transactions (
    id UUID PRIMARY KEY,
    financial_account_id UUID NOT NULL,
    installment_plan_id UUID,
    provider_transaction_id VARCHAR(255) NOT NULL,
    description VARCHAR(255) NOT NULL,
    merchant_name VARCHAR(255),
    amount NUMERIC(19, 2) NOT NULL,
    currency_code VARCHAR(3) NOT NULL,
    type VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL,
    transaction_date TIMESTAMP WITH TIME ZONE NOT NULL,
    posted_at TIMESTAMP WITH TIME ZONE NOT NULL,
    installment_number INTEGER,

    CONSTRAINT fk_transaction_account FOREIGN KEY (financial_account_id) REFERENCES financial_accounts (id),
    CONSTRAINT fk_transaction_installment_plan FOREIGN KEY (installment_plan_id) REFERENCES installment_plans (id),
    CONSTRAINT uk_transaction_account_provider_id UNIQUE (financial_account_id, provider_transaction_id),
    CONSTRAINT chk_installment_number CHECK (installment_number IS NULL OR installment_number > 0)
);

CREATE INDEX idx_transactions_account_date ON financial_transactions (financial_account_id, transaction_date DESC);

CREATE INDEX idx_transactions_installment_plan ON financial_transactions (installment_plan_id);
