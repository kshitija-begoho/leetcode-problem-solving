# Rewards drill: practice for Bilt's technical screen (round 2)

A small credit-card rewards service with **7 failing tests**. It's an original practice project, built to match what candidates report about Bilt's technical round: fix failing JUnit tests in a rewards project, with gotchas in parsing, mapping and database constraints, plus SQL.

## Setup (once)
A standalone Gradle project, set up the same way as your `interview-practice` folder.
- **IntelliJ:** File → Open → choose `bilt-rewards-drill/build.gradle` → Open as Project. Or, with the repo already open: Gradle tool window → **+** (Link Gradle Project) → pick `bilt-rewards-drill`. Then right-click `src/test/java` → Run 'All Tests'.
- **Terminal:** `cd bilt-rewards-drill` then `gradle test`.
- The database is in-memory H2. Nothing to install.

## Before you start: turn AI help OFF (the technical screen has no AI assistant)
In IntelliJ, disable everything that writes code for you:
- **Plugins:** Settings → Plugins → Installed → disable *JetBrains AI Assistant* and *GitHub Copilot*, if you have them.
- **Full-line completion:** Settings → Editor → General → Inline Completion → turn it off.
- Normal autocomplete (method names after a dot) is fine. That's what the real round gives you.

## Run it TIMED, like the real thing (her rule, Dec 23)
The reported real round is **live**: an engineer watches, you talk, they nudge, and you can look up syntax. It had **3 failing tests** plus a SQL change. This drill has **7**, so it's harder on purpose.

**Two modes:**
- **Mock (60 min, realistic; hard stop at 90):** 3 tests plus 1 SQL change, like the reported round: `calculatesTriplePointsForRestaurants`, `centsCountBeforeRoundingDown`, `reprocessingTheSameBatchDoesNotAwardTwice`, then `q4_points_with_case.sql`.
  | Clock | Phase |
  |---|---|
  | 0:00–0:05 | Read the failing tests, run them, say your plan out loud |
  | 0:05–0:35 | The 3 tests: reproduce, state a guess, smallest fix, re-run ALL |
  | 0:35–0:50 | SQL change |
  | 0:50–0:55 | Edge cases you'd add a test for |
  | 0:55–1:00 | Clean up and sum up: what was wrong, why the fix works, the trade-offs |
  **Tired-day fallback:** stop at 0:35 (tests only).
  Bilt publishes no time limit. Reports say about 1.5 h of live pair programming (2024) or a 2-hour online assignment, and similar rounds run 45–90 min. Claude scores the run on the 14-point scorecard in `guides/14_bilt_coding_round_research.md` and **counts hints**. Taking a nudge fast is good, but needing many is a signal.
- **Full practice (about 100 min):** everything below, with the checkpoint table. Do this one first, then the mock on another day.

Start a timer and say "start" in the coding thread. Claude plays the interviewer: you narrate in chat, and Claude nudges you the way the real one would.

| Checkpoint | Target |
|---|---|
| 0:05 | All tests run, every failure read, plan said out loud |
| 0:20 | Tests 1–3 green (points rules) |
| 0:35 | Tests 4–5 green (CSV) |
| 0:55 | Tests 6–7 green (database) |
| 1:15 | Part 2 done |
| 1:40 | SQL q1–q4 done |

Behind at a checkpoint? Say so, skip ahead, and come back later. That's a real-interview skill too. Afterwards, Claude tells you where the time went.

## Part 1: Fix the failing tests (time box: 55 min)
Run all tests. **7 fail.** The tests are the spec. Fix the **main code**, never the tests.

Suggested order (easiest first):
1. `PointsCalculatorTest.calculatesTriplePointsForRestaurants`
2. `PointsCalculatorTest.centsCountBeforeRoundingDown`
3. `PointsCalculatorTest.refundRemovesPoints`
4. `MerchantCsvParserTest.categoryIsCaseInsensitiveAndUnknownMapsToOther`
5. `MerchantCsvParserTest.quotedNameMayContainComma`
6. `RewardProcessorTest.reprocessingTheSameBatchDoesNotAwardTwice`
7. `RewardProcessorTest.unknownMerchantIsRejectedAndTheRestStillProcess`

**Say it out loud like in the interview (the loop for every test):**
1. **Read the test name and the assertion.** What does the business rule say?
2. **Expected vs actual.** "Expected 60, got 40, so it's multiplying by 2, not 3."
3. **Find the line.** Read the class comment (the rules) and then the code.
4. **Smallest fix**, then **re-run ALL tests** so you don't break the others.
5. **Name the gotcha** in one sentence (for example, "money must be BigDecimal, round once at the end").

Stuck for more than 10 minutes on one test? Open `HINTS.md`. The hints come in levels, so read one at a time.

## Part 2: Extend it (time box: 20 min)
New business rule: **RENT earns 1 point per dollar, capped at 1,000 points per transaction.** A $1,500 rent payment earns 1,000.
- **Write the test first** in `PointsCalculatorTest`, then make it pass.
- Then say out loud: which existing test now needs changing (`awardsPointsForTravelBatch` pays $1,500 rent), and why? In the interview, *noticing* that is the point.

## Part 3: SQL (time box: 25 min)
Write one query per file in `sql/`. `SqlExercisesTest` runs them against sample data (inserted directly, so Part 1 doesn't matter here).
1. `q1_restaurant_points_per_user.sql`: user_id and total restaurant points, ordered by user_id.
2. `q2_merchants_without_transactions.sql`: names of merchants with no transactions.
3. `q3_top2_merchants_by_spend.sql`: merchant name and total amount, highest first, top 2 only.
4. `q4_points_with_case.sql`: per user, recompute points from **amount** with `CASE`: RESTAURANT ×3, TRAVEL ×2, everything else ×1, rounded down, ordered by user_id. (Reports say Bilt asks you to *change a query to add a rule like this*.)

Tables: `merchants(id, name, category)` and `transactions(id, user_id, merchant_id, amount, points)`. See `src/main/resources/schema.sql`.

## Talk while you work (this is graded)
One reported candidate passed every test and was still rejected. Narrate as you go: what the test expects, your guess, how you check it, and the trade-off of your fix.

## After: system design follow-up (talk it through, 10 min)
Reports say Bilt's design round builds on the same system. Practise answering: *"The bank sends a file of 1 million transactions every night. How do you process it so a crash halfway doesn't double-award or lose points?"* (Think: idempotency key, batches, retries, a dead-letter list for bad rows, reconciliation.)
