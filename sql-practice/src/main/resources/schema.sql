CREATE TABLE users (
    id           VARCHAR(10)  PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    city         VARCHAR(50)  NOT NULL,
    signup_date  DATE         NOT NULL,
    referred_by  VARCHAR(10)  REFERENCES users(id)   -- another user, or NULL
);

CREATE TABLE merchants (
    id        VARCHAR(10)  PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    category  VARCHAR(20)  NOT NULL
);

-- multiplier per category. Not every category has a row (OTHER is missing on purpose).
CREATE TABLE rewards_rules (
    category    VARCHAR(20) PRIMARY KEY,
    multiplier  INT         NOT NULL
);

CREATE TABLE transactions (
    id           VARCHAR(10)   PRIMARY KEY,
    user_id      VARCHAR(10)   NOT NULL REFERENCES users(id),
    merchant_id  VARCHAR(10)   NOT NULL REFERENCES merchants(id),
    amount       DECIMAL(12,2) NOT NULL,      -- negative = refund
    txn_date     DATE          NOT NULL
);
