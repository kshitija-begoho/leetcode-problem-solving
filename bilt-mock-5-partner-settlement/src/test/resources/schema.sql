CREATE TABLE partner_offers (
    partner_code VARCHAR(64) NOT NULL,
    starts_on DATE NOT NULL,
    ends_before DATE,
    points_per_dollar INTEGER NOT NULL CHECK (points_per_dollar BETWEEN 1 AND 10),
    PRIMARY KEY (partner_code, starts_on),
    CHECK (ends_before IS NULL OR starts_on < ends_before)
);

CREATE TABLE member_wallets (
    member_id VARCHAR(64) PRIMARY KEY,
    balance BIGINT NOT NULL CHECK (balance >= 0)
);

CREATE TABLE credit_ledger (
    partner_code VARCHAR(64) NOT NULL,
    event_id VARCHAR(64) NOT NULL,
    member_id VARCHAR(64) NOT NULL,
    points INTEGER NOT NULL CHECK (points >= 0),
    PRIMARY KEY (partner_code, event_id)
);

INSERT INTO member_wallets (member_id, balance) VALUES ('ada', 100), ('bea', 0);
INSERT INTO partner_offers (partner_code, starts_on, ends_before, points_per_dollar) VALUES
    ('CAFE', DATE '2027-01-01', NULL, 2),
    ('CAFE', DATE '2027-02-10', DATE '2027-02-15', 5),
    ('RAIL', DATE '2027-02-01', DATE '2027-02-08', 3);
