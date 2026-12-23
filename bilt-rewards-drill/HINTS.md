# Hints (read ONE level at a time)

## 1. calculatesTriplePointsForRestaurants
- L1: Expected 60 for $20. What multiplier does the code use?
- L2: Look at the `switch` in `multiplier`.

## 2. centsCountBeforeRoundingDown
- L1: 19.99 × 3 = 59.97 → 59. Where are the cents being lost?
- L2: `amount.intValue()` drops the cents **before** multiplying. Multiply the BigDecimal first, then round down once.
- L3: `BigDecimal.multiply(...)`, then `.setScale(0, RoundingMode.DOWN)`, then `.intValueExact()`.

## 3. refundRemovesPoints
- L1: A refund is a negative amount. Which call throws the sign away?
- L2: Once fix 2 is done properly, does `Math.abs` still need to be there? (`RoundingMode.DOWN` rounds toward zero, so -29.97 becomes -29, and that's correct for a refund.)

## 4. categoryIsCaseInsensitiveAndUnknownMapsToOther
- L1: `Category.valueOf("restaurant")` throws. Two problems: the letter case, and unknown values.
- L2: Upper-case the text first. Catch `IllegalArgumentException` and fall back to `OTHER`.

## 5. quotedNameMayContainComma
- L1: `split(",")` sees 4 parts in `M3,"Joe's Pizza, Inc.",RESTAURANT`.
- L2: The id has no comma and the category has no comma. Only the middle can. Use the **first** comma and the **last** comma (`indexOf` / `lastIndexOf`), then strip the quotes.
- L3: In real life you'd say: "In production I'd use a CSV library (OpenCSV or Apache Commons CSV) rather than hand-parse."

## 6. reprocessingTheSameBatchDoesNotAwardTwice
- L1: Read the exception: *primary key violation* on `transactions(id)`. The database is protecting you, but the code crashes.
- L2: Make the batch **idempotent**: if a transaction id is already stored, skip it.
- L3: Option A: `SELECT 1 FROM transactions WHERE id = ?` before inserting. Option B: catch the constraint violation for that row and continue. Be ready to say which you'd pick and why (A is clearer. B avoids a race between two workers. In production you'd use `INSERT ... ON CONFLICT DO NOTHING` / `MERGE`).

## 7. unknownMerchantIsRejectedAndTheRestStillProcess
- L1: The exception is a *foreign key* violation: merchant `NOPE` doesn't exist.
- L2: `categoryOf` quietly returns `OTHER` for an unknown merchant. Is that what the rules say? The rule says unknown merchant means **reject**.
- L3: Return `null` (or `Optional.empty()`) when the merchant is missing, add the id to `rejected`, and `continue`.
