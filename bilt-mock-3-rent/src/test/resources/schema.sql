CREATE TABLE rent_payments (
    payment_id VARCHAR(64) PRIMARY KEY,
    member_id VARCHAR(64) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    statement_month CHAR(7) NOT NULL,
    reverses_payment_id VARCHAR(64)
);

CREATE TABLE rent_points (
    payment_id VARCHAR(64) PRIMARY KEY REFERENCES rent_payments (payment_id),
    member_id VARCHAR(64) NOT NULL,
    statement_month CHAR(7) NOT NULL,
    base_points INTEGER NOT NULL,
    bonus_points INTEGER NOT NULL
);
