CREATE TABLE merchants (
    merchant_code VARCHAR(64) PRIMARY KEY,
    category VARCHAR(32) NOT NULL
);

CREATE TABLE bank_transactions (
    transaction_id VARCHAR(64) PRIMARY KEY,
    merchant_code VARCHAR(64) NOT NULL,
    amount DECIMAL(8, 2) NOT NULL
);

CREATE TABLE rewards (
    transaction_id VARCHAR(64) PRIMARY KEY REFERENCES bank_transactions (transaction_id),
    base_points INTEGER NOT NULL,
    bonus_points INTEGER NOT NULL
);

INSERT INTO merchants (merchant_code, category) VALUES
    ('M145', 'RESTAURANT'),
    ('M672', 'GROCERY');
