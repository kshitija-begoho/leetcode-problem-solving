# Why this mock looks like this

Written by Claude as practice, not taken from Bilt. It copies the **format** of `bilt-coding-round` (a small Java + H2 project, 5 tests with 3 failing, a SQL file used by the code, 60 minutes), which matches the candidate reports collected in `bilt-coding-round/RESEARCH.md`. Those are anecdotal: Bilt doesn't publish its prompts.

The domain is rent, because Bilt's public product is rewards on rent payments. Every rule here (the 10,000 cap, the 250 bonus on or before the 5th, the reversal policy) was invented for practice and isn't Bilt's real policy.

The three bugs target the areas that cost time in mocks #1 and #2: dates and time zones, a SQL aggregate, and rounding plus reading the original record back from the database.
