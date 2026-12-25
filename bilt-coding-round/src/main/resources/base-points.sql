SELECT FLOOR(t.amount) AS base_points
FROM bank_transactions t
WHERE t.transaction_id = ?
