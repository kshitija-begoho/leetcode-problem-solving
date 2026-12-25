CREATE TABLE partners (
    partner_code VARCHAR(16) PRIMARY KEY,
    miles_per_100_points INTEGER NOT NULL,
    active BOOLEAN NOT NULL
);

CREATE TABLE balances (
    member_id VARCHAR(64) PRIMARY KEY,
    points INTEGER NOT NULL CHECK (points >= 0)
);

CREATE TABLE transfers (
    transfer_id VARCHAR(64) PRIMARY KEY,
    member_id VARCHAR(64) NOT NULL,
    partner_code VARCHAR(16) NOT NULL,
    points INTEGER NOT NULL,
    miles INTEGER NOT NULL CHECK (miles >= 0),
    status VARCHAR(16) NOT NULL,
    reason VARCHAR(200)
);

INSERT INTO partners VALUES ('AERO', 100, TRUE), ('SKYWAYS', 150, TRUE), ('OLDAIR', 100, FALSE);
INSERT INTO balances VALUES ('member-1', 5000), ('member-2', 1500);
