# Mock #4: points transfers to travel partners

**60 minutes · Java and SQL · 3 failing tests · no AI**

Members can move their points to a travel partner's loyalty program. A nightly job reads the transfer file, takes the points from the member's balance, asks the partner's API to credit the miles, and records each transfer. Support says some partners' miles look wrong in our records, one member's overdraft stopped the whole night's file, and product has a new rule that nobody has built yet. Three tests are failing. Get the suite green and explain how you checked each fix.

## Before you start the timer (2 minutes)

1. Open **this folder** (`bilt-mock-4-transfers`) in the editor, and run the terminal from the same folder (`pwd`).
2. Run `gradle test`. You should see **5 tests, 3 failures**.
3. Setup check: change any number in a test, run it, and see the output change. Then undo it. If nothing changes, you're running a different copy.

Then start the timer. Keep the test assertions as they are, and make your changes in `src/main`. Focused re-run:
`gradle test --tests "transfers.TransferProcessorTest.milesFollowThePartnersRate"`

## Requirements

- **File.** The header is `transfer_id,member_id,partner_code,points`. `points` is a whole number. Blank and malformed rows are skipped.
- **Partners.** The `partners` table gives each partner's rate as **miles per 100 points**. An unknown or inactive partner is `REJECTED`.
- **Miles.** `miles = points × rate ÷ 100`, as a whole number.
- **Balance.** A member can't transfer more points than their balance. The database also refuses a negative balance. A transfer above the balance is `REJECTED`, the balance doesn't change, the partner isn't called, and **the rest of the file keeps going**.
- **New rule from product (not built yet).** A transfer must be **at least 1,000 points** and in **steps of 100** (1,000, 1,100, 1,200 …). Anything else is `REJECTED`, with no debit and no partner call.
- **Partner outage.** If the partner's API fails, nothing was credited there. The member keeps their points, the transfer is recorded as `FAILED`, and the file keeps going.
- **Records.** Every transfer row stores the **points** taken and the **miles** credited (0 when nothing was credited) and a status: `COMPLETED`, `REJECTED` or `FAILED`.
- **Replays.** A `transfer_id` that's already recorded is ignored.
- The debit rule lives in `src/main/resources/debit.sql`. You may fix the balance problem in SQL or in Java, but be ready to say why you chose that place.

## Run it as a live round

| Clock | Target |
| --- | --- |
| 0–8 min | Run the tests, read the three failing names and their asserts, and trace one transfer through `TransferProcessor`. |
| 8–45 min | Fix the three failures. For each one, say what you expected, what happened, and what you'll check next. Re-run the whole suite after each fix. |
| 45–55 min | Name two boundary cases you'd test next, and say why. |
| 55–60 min | Explain what happens if the partner's API times out **after** it actually credited the miles. |

**Self-check.** All 5 tests green, each fix explained with the assert that proved it, and no debug prints left. Record your time and every hint you used.

## Optional follow-up (15 minutes, the design round builds on this)

The partner API is a real HTTP service that sometimes times out. Sketch how you'd make tonight's job safe to retry without crediting miles twice, and how you'd find transfers where our record and the partner's disagree.
