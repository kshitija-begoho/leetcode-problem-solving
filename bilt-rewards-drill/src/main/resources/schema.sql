CREATE TABLE merchants (
    id        VARCHAR(20)  PRIMARY KEY,
    name      VARCHAR(200) NOT NULL,
    category  VARCHAR(20)  NOT NULL
);

CREATE TABLE transactions (
    id           VARCHAR(40)   PRIMARY KEY,
    user_id      VARCHAR(20)   NOT NULL,
    merchant_id  VARCHAR(20)   NOT NULL REFERENCES merchants(id),
    amount       DECIMAL(12,2) NOT NULL,
    points       INT           NOT NULL
);
