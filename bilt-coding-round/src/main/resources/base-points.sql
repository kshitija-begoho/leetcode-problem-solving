With join_table as (select b.*,CASE m.category 
when 'RESTAURANT' then 3
else 1 
end as multi 
from bank_transactions b left outer join merchants m 
on b.merchant_code = m.merchant_code)
SELECT  FLOOR(t.amount*multi) AS base_points
FROM join_table t
WHERE t.transaction_id = ?


