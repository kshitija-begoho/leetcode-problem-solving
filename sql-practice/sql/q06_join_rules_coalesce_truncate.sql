-- Q06 · 3-table join, LEFT JOIN to a rules table, COALESCE default, TRUNCATE
-- Points per transaction using the rewards_rules table. A category missing from
-- rewards_rules earns x1. Points = amount x multiplier, rounded toward zero (so a refund
-- loses exactly what it earned). Columns: transaction id, points. Order by transaction id.
-- Write your query below (no semicolon needed). Run SqlPracticeTest > q06_join_rules_coalesce_truncate.

