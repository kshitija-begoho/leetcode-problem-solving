# SQL practice

36 small SQL tasks on one rewards dataset (33 queries and 3 data changes). Each file in `sql/` has the task written at the top. Write the query under it, then run its test.

## Setup (once)
Same as `bilt-rewards-drill`: **File → Open → `sql-practice/build.gradle` → Open as Project**. The database is H2 (H2 Database Engine, a small Java database) running in memory, so there's nothing to install.

## How to practice
1. Open `sql/qNN_....sql` and read the task in the comment.
2. Write the query below it. A trailing semicolon is fine.
3. Open `src/test/java/sqlpractice/SqlPracticeTest.java` and click ▶ next to the matching test.
4. Red? The message shows the rows you returned next to the rows expected. Numbers match by value (250 = 250.00). NULL shows as `null`. Row order matters, so check your ORDER BY.

Time yourself. Aim for **under 5 minutes a query** by the end. Say the plan out loud first ("I need every user, so LEFT JOIN from users").

## The data (`src/main/resources/data.sql`)
- `users(id, name, city, signup_date, referred_by)`: `referred_by` points to another user (self join).
- `merchants(id, name, category)`: categories RESTAURANT, TRAVEL, GROCERY, OTHER.
- `rewards_rules(category, multiplier)`: OTHER is missing on purpose, and GAS has no merchants.
- `transactions(id, user_id, merchant_id, amount, txn_date)`: negative amount = refund. T08 and T09 are a planted duplicate.

Read `data.sql` once before you start. It's only about 25 rows.

## The 36 tasks
| # | File | Topic |
|---|---|---|
| 01 | `q01_inner_join.sql` | INNER JOIN |
| 02 | `q02_left_join_is_null.sql` | LEFT JOIN + IS NULL (anti-join) |
| 03 | `q03_left_join_count_zero.sql` | LEFT JOIN + COUNT (keep zero rows) |
| 04 | `q04_self_join.sql` | SELF JOIN |
| 05 | `q05_right_join.sql` | RIGHT JOIN |
| 06 | `q06_join_rules_coalesce_truncate.sql` | 3-table join, LEFT JOIN to a rules table, COALESCE default, TRUNCATE |
| 07 | `q07_group_by_having.sql` | GROUP BY + HAVING |
| 08 | `q08_case_inside_sum_pivot.sql` | CASE inside SUM (pivot) |
| 09 | `q09_rounding_functions.sql` | ROUND vs FLOOR vs CEIL vs TRUNCATE |
| 10 | `q10_coalesce_total.sql` | LEFT JOIN + SUM + COALESCE |
| 11 | `q11_count_distinct.sql` | COUNT(DISTINCT ...) |
| 12 | `q12_scalar_subquery.sql` | Scalar subquery in WHERE |
| 13 | `q13_in_subquery.sql` | IN (subquery) |
| 14 | `q14_not_exists.sql` | NOT EXISTS (correlated) |
| 15 | `q15_correlated_subquery_max.sql` | Correlated subquery |
| 16 | `q16_derived_table_avg.sql` | Subquery in FROM (derived table) |
| 17 | `q17_cte.sql` | WITH (CTE = Common Table Expression) |
| 18 | `q18_row_number_latest.sql` | ROW_NUMBER() OVER (PARTITION BY ...) |
| 19 | `q19_rank_vs_dense_rank.sql` | RANK() and DENSE_RANK() |
| 20 | `q20_running_total.sql` | SUM() OVER (ORDER BY ...) running total |
| 21 | `q21_lag.sql` | LAG() + date difference |
| 22 | `q22_dates_extract.sql` | EXTRACT / dates + GROUP BY |
| 23 | `q23_find_duplicates.sql` | GROUP BY + HAVING COUNT > 1 (find duplicates) |
| 24 | `q24_second_highest.sql` | Second highest (OFFSET, or MAX below MAX) |
| 25 | `q25_union_all.sql` | UNION ALL + literal columns |
| 26 | `q26_full_outer_join.sql` | FULL OUTER JOIN (and how to write it when the database has none) |
| 27 | `q27_cross_join.sql` | CROSS JOIN |
| 28 | `q28_select_distinct.sql` | SELECT DISTINCT |
| 29 | `q29_like_and_strings.sql` | LIKE + UPPER / string functions |
| 30 | `q30_between_dates.sql` | BETWEEN with dates (inclusive) |
| 31 | `q31_is_null_trap.sql` | IS NULL (and why = NULL returns nothing) |
| 32 | `q32_top_n_per_group.sql` | Top N per group (ROW_NUMBER <= 2) |
| 33 | `q33_intersect_except.sql` | INTERSECT (and EXCEPT) |
| 34 | `q34_update_with_case.sql` | UPDATE with CASE (one statement) |
| 35 | `q35_delete_duplicates.sql` | DELETE duplicates, keep one |
| 36 | `q36_insert_if_missing.sql` | Idempotent INSERT (INSERT ... SELECT ... WHERE NOT EXISTS) |

Suggested order: 01–05 and 26–27 joins · 06–11 and 28 aggregates, CASE, DISTINCT · 12–17 and 33 subqueries, CTE (Common Table Expression), set operators · 18–21 and 32 window functions · 22–25 and 29–31 dates, strings, NULL, classics · 34–36 UPDATE, DELETE, INSERT.

When to use which: see the **C: SQL concepts** page.

Want to try the same queries again later? `git stash` your answers, or copy them to a `my_answers/` folder first.
