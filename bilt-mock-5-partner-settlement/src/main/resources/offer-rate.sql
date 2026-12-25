SELECT offers.points_per_dollar
FROM partner_offers AS offers
CROSS JOIN (VALUES (CAST(? AS DATE))) AS purchase(purchased_on)
WHERE offers.partner_code = ?
  AND offers.starts_on <= purchase.purchased_on
ORDER BY offers.starts_on DESC
FETCH FIRST 1 ROW ONLY
