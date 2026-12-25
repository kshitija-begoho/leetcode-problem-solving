-- Q26 · FULL OUTER JOIN (and how to write it when the database has none)
-- Line up the categories merchants use with the categories rewards_rules has, side by side,
-- with null where one side is missing. H2 (like MySQL) has no FULL OUTER JOIN, so build it
-- from a LEFT JOIN UNION a RIGHT JOIN. Columns: merchant category, rule category. Order by
-- whichever of the two is not null.
-- Write your statement below (no semicolon needed). Run SqlPracticeTest > q26_full_outer_join.

