# Why this mock looks like this

This is original practice material. The partner names, rates and rules are invented. It is not an official Bilt exercise.

What public candidate reports say about Bilt's technical round after the screen, and how this mock reflects it:

| Report | What it says | In this mock |
| --- | --- | --- |
| Taro, Senior Backend Engineer, New York (Sept 2024) | Round 1 in GitHub Codespaces, in an existing codebase: "a few requirements", some bugs, some failing tests. The final design round builds on the same project: a service that loads a bank's CSV, makes a third-party HTTP call per transaction, then scales it out. | One test is a **new requirement** (minimum and step), not a bug. A partner API stands in for the third-party HTTP call. The follow-up is the design round's question. |
| Taro, Senior Backend Engineer (second report, same period) | Online coding: fixing failing tests, "found a bug in the test suite". Then a design round: load a file from a bank, calculate points, notify users, write to a database. | Failing tests in a file-to-database job. |
| Blind, "SWE interview at Bilt Rewards" | A Java practical, not LeetCode: broken tests with "gotchas" about **database constraints** and **data mapping**. The design round adds retries and edge cases. | Bug 1 is **data mapping** (two values bound to the wrong columns). Bug 2 is a **database CHECK constraint** that stops the whole file. |
| PracHub, Bilt Rewards question list | "Repair and extend a transaction reward processor" (parsing, rules, DB writes, queries); "Debug and fix failing unit tests in Java" (three failing tests). | Three failing tests, repair plus extend. |
| Codemia, "Repair and extend a transaction reward processor" | The interviewer wants concrete bugs named, and asks about redelivery (idempotency) and rules as configuration. | Partner rates come from a table, and replays are ignored. |

Sources: jointaro.com (Bilt Senior Backend Engineer interview experiences, Sept 2024), teamblind.com/post/swe-interview-at-bilt-rewards-vovojwgg, prachub.com/companies/bilt-rewards, codemia.io/practice/repair-and-extend-a-transaction-reward-processor. Read on 2026-12-25.

What's new compared with mocks 1–3: a **feature to build** inside a fix-the-tests round, a **database constraint** failure, a **swapped column** mapping, and a **transaction rollback** when the third-party call fails (that part already works, so read it and explain it).
