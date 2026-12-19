# Fault injection – HD-125: reopen limit and 7-day boundary (SR-9, SR-10, SR-26)

- Owner: Sinem Tanrıver
- Date: 19 Dec 2026, all runs `./mvnw test` (full suite, PostgreSQL in Testcontainers) on Sinem's machine
- Method: one fault at a time in `ReopenPolicy`, full suite, record the failing tests, restore the file with `git checkout`, full suite again. **No fault was ever committed** – the branch history only has this document.
- Baseline before the faults: 108 tests, 0 failures, 0 errors.
- Why these two: both are boundary rules that are easy to get wrong by one character, and F2 sits in code that two features share (reopen window SR-10 and auto-close SR-26).

## F1 – `ReopenPolicy.canReopen`: `previousReopens < MAX_REOPENS` → `<=`

Effect if it reached main: a third reopen would be allowed (SR-9).

| | Tests run | Failures | Errors |
|---|---|---|---|
| With the fault | 108 | 2 | 0 |
| After restore | 108 | 0 | 0 |

Caught by:

| Test | Result | Requirement it protects | Layer |
|---|---|---|---|
| `TicketTest.thirdReopenIsRejectedAndCountStaysTwo` | failure | SR-9 | domain |
| `ReopenPolicyTest.canReopenOnlyBelowLimit` [3] | failure | SR-9 | unit (policy) |

## F2 – `ReopenPolicy.isWithinReopenWindow`: `!now.isAfter(deadline)` → `now.isBefore(deadline)`

Effect if it reached main: a reopen at exactly 7 days would be rejected (SR-10); auto-close uses the same window (SR-26).

| | Tests run | Failures | Errors |
|---|---|---|---|
| With the fault | 108 | 3 | 1 |
| After restore | 108 | 0 | 0 |

Caught by:

| Test | Result | Requirement it protects | Layer |
|---|---|---|---|
| `AutoCloseJobTest.ticketChangedByAnotherUserIsSkippedAndTheOtherTicketsAreStillClosed` | failure | SR-26 nightly job (SR-20 for the concurrent reopen) | integration (PostgreSQL in Testcontainers) |
| `TicketTest.reopenExactlySevenDaysAfterResolutionIsAccepted` | error | SR-10 | domain |
| `TicketAutoCloseTest.resolvedTicketStaysResolvedExactlySevenDaysAfterResolution` | failure | SR-26 (window shared with SR-10) | domain |
| `ReopenPolicyTest.reopenIsAllowedOnlyWithinSevenDaysAfterResolution` [2] | failure | SR-10 | unit (policy) |

## Conclusion

- Both faults were caught by the existing suite; no test had to be written for this exercise.
- F1 was caught in: domain, unit (policy).
- F2 was caught in: domain, integration (PostgreSQL in Testcontainers), unit (policy). One wrong character in the shared window broke the reopen rule **and** auto-close – the boundary tests of HD-89, HD-105 and HD-116 (exactly 7 days allowed, +1 s rejected) are what catch it.
- The parameterised boundary cases (`P7D` vs `PT168H1S`, 2 previous reopens) are the cheapest place to catch these faults; the domain and integration tests confirm the effect on the real workflow.
- Limitation: two hand-picked faults, not a mutation-testing tool (PIT); a wider run is out of scope for this course project.

## Raw evidence

The summary lines and failing-test lines of each run are in `docs/evidence/fault-injection/` (`f1.txt`, `f2.txt`; full logs were kept locally in `/tmp`).
