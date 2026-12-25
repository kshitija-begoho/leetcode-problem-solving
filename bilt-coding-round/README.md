# Bilt Rewards backend coding mock

**60 minutes · Java and SQL · 3 failing tests**

You’ve inherited a batch job that reads a bank’s transaction file, calculates rewards, looks up a bonus from a partner service, and writes the results to a database. Three tests are failing. Get the suite green and walk your interviewer through how you verified your fixes.

## Start the mock

### In browser-based GitHub Codespaces

1. Open a **Blank** template from [GitHub Codespaces](https://github.com/codespaces). Drag the drill archive into the Codespaces Explorer. A blank Codespace provides Java and Gradle and can hold the practice files before you publish any repository. [GitHub setup guide](https://docs.github.com/en/codespaces/developing-in-a-codespace/creating-a-codespace-from-a-template)
2. Open the integrated terminal, run `mkdir -p bilt-coding-round && unzip -q bilt-coding-round-codespaces.zip -d bilt-coding-round`, and open the extracted `bilt-coding-round` folder with **File → Open Folder**. The folder’s VS Code settings disable Copilot chat and inline AI suggestions. [VS Code settings guide](https://code.visualstudio.com/docs/setup/copilot#_remove-ai-features-from-vs-code)
3. Run `gradle test` in the newly opened folder. Start the practice timer after the environment and dependencies are ready.

### Locally

From this folder, run `gradle test`. In IntelliJ, open `bilt-coding-round/build.gradle` as its own Gradle project and run `RewardProcessorTest`. The project uses Java 17 source compatibility, an in-memory H2 database, and a scripted bonus client. It runs with the JDK and Gradle already used in this workspace. After dependencies are cached, `gradle --offline test` also works.

The starting result is **5 tests, 3 failures**. Start your timer with the first run after setup. Keep the test assertions intact and make changes in `src/main`. Start with the regression you can explain most clearly. For a focused rerun, use `gradle test --tests "*RewardProcessorTest.usesMerchantCategoryWhenCalculatingBasePoints"`.

## Requirements

- **File import.** The header is `transaction_id,merchant_code,amount`. It’s always present. Fields are unquoted and can have surrounding whitespace. Ignore blank lines and skip malformed rows. A valid row has exactly three fields, a present ID and merchant code, and a positive decimal amount up to `100000.00` with at most two fractional digits. Amounts are written with digits before the optional decimal point. IDs and codes are at most 64 characters in the bank feed.
- **Duplicate transactions.** The first valid row for an ID wins, even when a later row or replay has a different amount. Only call the bonus service for newly accepted IDs.
- **Base points.** A dollar earns three points at a merchant categorized as `RESTAURANT` and one point everywhere else, including merchants missing from the directory. Calculate points on the full amount and round down once. Apply the rule by updating the existing `base-points.sql` query.
- **Bonus points.** The partner service returns a separate bonus for a newly accepted transaction. A transient error allows one more attempt. A permanent error or exhaustion leaves the bonus at zero, preserves the base points, and lets the batch continue. The test client produces these outcomes immediately.

## Run it as a live round

| Clock | Target |
| --- | --- |
| 0–8 min | Run the tests, read the assertions, and trace one transaction through the project. |
| 8–45 min | Fix the three failures. For each fix, say what you expected, what happened, and what you’ll check next. |
| 45–55 min | Rerun the full suite and explain one boundary case you would test next. |
| 55–60 min | Walk through which parts of a failed import are safe to replay. |

Use the editor, terminal, and syntax references for the no-AI round.

**Self-check.** Aim for all three regressions fixed and both control tests still green. Be ready to point to the assertion that confirmed each change and explain your replay behavior using a specific transaction ID. Record your time and any hints used.

## Optional follow-up · 15 minutes

An interviewer asks for restaurant multipliers to change on a future date without a deploy. Sketch a small change to the current project. Explain which rule applies if the same bank file is replayed after the rate changes, and name one test you would add.

The [research notes](RESEARCH.md) explain the evidence behind the difficulty and timing.
