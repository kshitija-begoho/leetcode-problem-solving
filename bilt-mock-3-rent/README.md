# Mock #3: rent rewards batch

**60 minutes · Java and SQL · 3 failing tests · no AI**

A nightly job reads the bank's rent-payment file, works out the points each payment earns, and stores them. Some members say they lost their on-time bonus, some hit the monthly cap too early, and reversals don't cancel what was earned. Three tests are failing. Get the suite green and explain how you checked each fix.

## Before you start the timer (2 minutes)

1. Open **this folder** (`bilt-mock-3-rent`) in the editor, and run the terminal from the same folder (`pwd`).
2. Run `gradle test`. You should see **5 tests, 3 failures**.
3. Setup check: change any number in a test, run it, and see the output change. Then undo it. If nothing changes, you're running a different copy.

Then start the timer. Keep the test assertions as they are, and make your changes in `src/main`. Focused re-run:
`gradle test --tests "rent.RentPointsProcessorTest.monthlyCapLimitsBasePointsOnly"`

## Requirements

- **File.** The header is `payment_id,member_id,amount,paid_at,reverses_payment_id`. `paid_at` is an ISO-8601 UTC instant (for example `2027-02-06T03:00:00Z`). `reverses_payment_id` is empty for an ordinary payment.
- **Program calendar.** Every date rule uses the program's time zone, **America/New_York**: the statement month, and the on-time day.
- **Base points.** One point per whole dollar of rent, dropping the cents.
- **Monthly cap.** A member earns at most **10,000 base points** per statement month. Bonus points don't count toward the cap and are never capped. A payment that would go over the cap earns only what's left.
- **On-time bonus.** A positive payment made on or before the **5th** of the month (program calendar) earns **250** bonus points.
- **Reversals.** A row with a `reverses_payment_id` cancels that earlier payment: it records **exactly minus** the base and bonus points the original payment was awarded, even if the original was capped. A reversal never earns a bonus of its own.
- **Replays.** The first row for a `payment_id` wins. A later row with the same id is ignored.
- The monthly-usage rule lives in `src/main/resources/monthly-usage.sql`. Fix the SQL there rather than working around it in Java.

## Run it as a live round

| Clock | Target |
| --- | --- |
| 0–8 min | Run the tests, read the three failing names and their asserts, and trace one payment through `RentPointsProcessor`. |
| 8–45 min | Fix the three failures. For each one, say what you expected, what happened, and what you'll check next. Re-run the whole suite after each fix. |
| 45–55 min | Name two boundary cases you'd test next, and say why. |
| 55–60 min | Explain what happens if tonight's file is replayed tomorrow. |

**Self-check.** All 5 tests green, each fix explained with the assert that proved it, and no debug prints left. Record your time and every hint you used.

## Optional follow-up (15 minutes)

The business wants the cap to change from 10,000 to 15,000 starting next March, without a deploy. Sketch the change, say which cap applies when a February payment arrives late in March, and name one test you'd add.
