# SQL practice

25 small queries on one rewards dataset. Each file in `sql/` has the task written at the top. Write the query under it, then run its test.

## Setup (once)
Same as `bilt-rewards-drill`: **File → Open → `sql-practice/build.gradle` → Open as Project**. The database is in-memory H2, so there's nothing to install.

## How to practice
1. Open `sql/qNN_....sql` and read the task in the comment.
2. Write the query below it. A trailing semicolon is fine.
3. Open `src/test/java/sqlpractice/SqlPracticeTest.java` and click ▶ next to the matching test.
4. Red? The message shows the rows you returned next to the rows expected. Numbers match by value (250 = 250.00). NULL shows as `null`. Row order matters, so check your ORDER BY.

Time yourself. Aim for **under 5 minutes a query** by the end. Say the plan out loud first ("I need every user, so LEFT JOIN from users").

## The data (`src/main/resources/data.sql`)
- `users(id, name, city, signup_date, referred_by)`: `referred_by` points to another user (self join).
- `merchants(id, name, category)`: categories RESTAURANT, TRAVEL, GROCERY, OTHER.
- `rewards_rules(category, multiplier)`: OTHER is missing on purpose.
- `transactions(id, user_id, merchant_id, amount, txn_date)`: negative amount = refund. T08 and T09 are a planted duplicate.

Read `data.sql` once before you start. It's only 25 rows.

## The 25 queries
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
| 17 | `q17_cte.sql` | WITH (CTE) |
| 18 | `q18_row_number_latest.sql` | ROW_NUMBER() OVER (PARTITION BY ...) |
| 19 | `q19_rank_vs_dense_rank.sql` | RANK() and DENSE_RANK() |
| 20 | `q20_running_total.sql` | SUM() OVER (ORDER BY ...) running total |
| 21 | `q21_lag.sql` | LAG() + date difference |
| 22 | `q22_dates_extract.sql` | EXTRACT / dates + GROUP BY |
| 23 | `q23_find_duplicates.sql` | GROUP BY + HAVING COUNT > 1 (find duplicates) |
| 24 | `q24_second_highest.sql` | Second highest (OFFSET, or MAX below MAX) |
| 25 | `q25_union_all.sql` | UNION ALL + literal columns |

Suggested order: 01–05 joins · 06–11 aggregates and CASE · 12–17 subqueries and CTE · 18–21 window functions · 22–25 dates, duplicates, classics.

Want to try the same queries again later? `git stash` your answers, or copy them to a `my_answers/` folder first.
