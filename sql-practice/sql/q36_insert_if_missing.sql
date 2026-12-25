-- Q36 · Idempotent INSERT (INSERT ... SELECT ... WHERE NOT EXISTS)
-- Add a rule for OTHER with multiplier 1, written so that running it twice does NOT fail and
-- does not add a second row (like reprocessing a batch). The test runs your statement twice.
-- Avoid MERGE here; use INSERT ... SELECT ... WHERE NOT EXISTS.
-- Write your statement below (no semicolon needed). Run SqlPracticeTest > q36_insert_if_missing.

