# Mock #5 — Partner rewards settlement

**60 minutes · Medium · Java and SQL · 5 tests with 3 failing at the start**

A nightly job imports purchases that partners have confirmed, calculates the rewards, and adds them to member wallets. The support team reports missing credits, incorrect offer rates, and a batch that can't recover after a wallet is provisioned late. Fix the three regressions and explain how you verified each one.

## Start the round

Open `bilt-mock-5-partner-settlement` as a Gradle project in IntelliJ or run `gradle test` from that folder in the Codespace terminal. The project uses Java 17, JUnit, and an in-memory H2 database. Start the timer when Gradle can run the suite and shows **5 tests completed, 3 failed**.

Read the failing assertions in `PartnerSettlementProcessorTest.java`. Make your changes in `src/main` and keep the test assertions intact. The following command reruns one test.

```bash
gradle test --tests 'settlement.PartnerSettlementProcessorTest.usesOfferActiveOnPurchaseDate'
```

## Requirements

- **File format.** The first line is `partner_code,event_id,member_id,purchased_on,amount`. A file contains one purchase per line and may contain blank lines. Nonblank rows have five unquoted fields, a date in `YYYY-MM-DD` format, and a positive dollar amount of at most `10000.00` with up to two decimal places. Identifiers are case-sensitive. You may assume valid input.
- **Event identity.** A partner's event ID is unique within that partner. Two partners may use the same ID and both purchases must earn points. An already credited event is ignored on replay, even if the new row contains a different amount or member.
- **Offer selection.** A partner offer applies from `starts_on` through the day before `ends_before`. A `NULL` end date means the offer has no scheduled end. If several offers are active, use the one with the latest start date. Use one point per dollar when no offer applies. Put the eligibility rule in `src/main/resources/offer-rate.sql`.
- **Points.** Multiply the full dollar amount by the selected integer rate, then round down to a whole point. Write the points to the credit ledger and add the same number to the member's wallet.
- **Failed writes and replay.** The ledger entry and wallet update for one event must commit together. If a member has no wallet, the import stops and reports the database error. Earlier credited events stay committed. Once the wallet exists, rerunning the same file credits the failed event and processes the remaining rows without duplicating previous credits. Imports run one at a time.

## Use the hour

| Time | What to do |
| --- | --- |
| 0–8 minutes | Run the suite, pick one failure, and trace the input to its assertion. |
| 8–45 minutes | Fix the three regressions. State your hypothesis before each test rerun. |
| 45–55 minutes | Run the full suite and explain which assertion covers each fix. |
| 55–60 minutes | Walk through a replay after a wallet failure. Explain what the database contains before and after the replay. |

**Optional follow-up (15 minutes).** Two workers will soon be able to import overlapping files at the same time. Describe what changes at the ledger and wallet boundaries, and propose one test that would catch a double credit.

This is an original practice scenario calibrated to the repository's earlier mocks and a [candidate account of a live Java and SQL debugging round](https://prachub.com/interview-experiences/bilt-rewards-software-engineer-interview-experience-passed-every-unit-test-still-rejected).
