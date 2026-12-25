INSERT INTO users VALUES
 ('U1','Asha','NYC',    DATE '2026-01-05', NULL),
 ('U2','Ben', 'NYC',    DATE '2026-02-10', 'U1'),
 ('U3','Chen','Boston', DATE '2026-03-15', 'U1'),
 ('U4','Dina','Boston', DATE '2026-04-20', 'U2'),
 ('U5','Eli', 'Chicago',DATE '2026-05-25', NULL);

INSERT INTO merchants VALUES
 ('M1','Blue Bottle',  'RESTAURANT'),
 ('M2','Delta',        'TRAVEL'),
 ('M3','Sweetgreen',   'RESTAURANT'),
 ('M4','Whole Foods',  'GROCERY'),
 ('M5','Never Used Co','OTHER');

INSERT INTO rewards_rules VALUES ('RESTAURANT',3), ('TRAVEL',2), ('GROCERY',1), ('GAS',2);

INSERT INTO transactions VALUES
 ('T01','U1','M1',  19.99, DATE '2026-11-01'),
 ('T02','U1','M2', 250.00, DATE '2026-11-03'),
 ('T03','U1','M4',  45.50, DATE '2026-11-10'),
 ('T04','U2','M1',  12.25, DATE '2026-11-02'),
 ('T05','U2','M3',  15.75, DATE '2026-11-05'),
 ('T06','U2','M3', -15.75, DATE '2026-11-06'),
 ('T07','U3','M2', 400.00, DATE '2026-12-01'),
 ('T08','U3','M4',  80.10, DATE '2026-12-02'),
 ('T09','U3','M4',  80.10, DATE '2026-12-02'),
 ('T10','U4','M1',   8.40, DATE '2026-12-05'),
 ('T11','U1','M3',  22.00, DATE '2026-12-07'),
 ('T12','U4','M2', 120.00, DATE '2026-12-09');
