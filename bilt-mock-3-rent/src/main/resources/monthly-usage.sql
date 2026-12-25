SELECT COALESCE(SUM(p.base_points + p.bonus_points), 0) AS used
FROM rent_points p
WHERE p.member_id = ?
  AND p.statement_month = ?
