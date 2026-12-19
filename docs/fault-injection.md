# Fault injection – HD-125: reopen limit and 7-day boundary, optimistic lock (SR-9, SR-10, SR-26, SR-20)

- Owner: Sinem Tanrıver
- Date: 19 Dec 2026, all runs `./mvnw test` (full suite, PostgreSQL in Testcontainers) on Sinem's machine
- Method: one fault at a time (F1, F2 in `ReopenPolicy`, F3 in `Ticket`), full suite, record the failing tests, restore the file with `git checkout`, full suite again. **No fault was ever committed** – the branch history only has this document.
- Reproduce: apply the exact change shown under a fault, run `./mvnw test`, then restore with `git checkout -- src/main` and run it again.
- Baseline before the faults: 108 tests, 0 failures, 0 errors.
- Why F1 and F2: both are boundary rules that are easy to get wrong by one character, and F2 sits in code that two features share (reopen window SR-10 and auto-close SR-26).
- Why F3 (suggested in the #91 review, idea from `docs/tdd/HD-111.md`): a fault that only the database layer can see.

## F1 – `ReopenPolicy.canReopen`: `previousReopens < MAX_REOPENS` → `<=`

Effect if it reached main: a third reopen would be allowed (SR-9).

Exact change (`src/main/java/com/group9/helpdesk/ticket/domain/ReopenPolicy.java`):

```diff
-        return previousReopens < MAX_REOPENS;
+        return previousReopens <= MAX_REOPENS;
```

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

Exact change (`src/main/java/com/group9/helpdesk/ticket/domain/ReopenPolicy.java`):

```diff
-        return !now.isAfter(reopenDeadline);
+        return now.isBefore(reopenDeadline);
```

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

## F3 – `Ticket`: `@Version` removed (optimistic locking, SR-20)

Effect if it reached main: two users changing the same ticket at the same time would both succeed and the later save would silently overwrite the earlier one (lost update, SR-20). The domain object behaves the same without the annotation, so only tests that go through PostgreSQL can notice.

Exact change (`src/main/java/com/group9/helpdesk/ticket/domain/Ticket.java`):

```diff
-    @Version
```

| | Tests run | Failures | Errors |
|---|---|---|---|
| With the fault | 108 | 2 | 2 |
| After restore | 108 | 0 | 0 |

Caught by:

| Test | Result | Requirement it protects | Layer |
|---|---|---|---|
| `AutoCloseJobTest.ticketChangedByAnotherUserIsSkippedAndTheOtherTicketsAreStillClosed` | failure | SR-20 lost update in the nightly job (SR-26) | integration (PostgreSQL in Testcontainers) |
| `TicketRepositoryTest.secondConcurrentChangeIsRejectedAndTheFirstOneIsKept` | failure | SR-20 lost update | integration (PostgreSQL in Testcontainers) |

Note: in the full run `HealthEndpointTest` (2 tests) also ended with ERROR after 0.002 s – the Spring context was not started for that class after the earlier failures in the same run. Run alone with the same fault (`./mvnw test -Dtest=HealthEndpointTest`) it passed 2/2, so these two errors are a side effect of the full run, not tests that detect the missing `@Version`. They are not counted above.

## Conclusion

- All three faults were caught by the existing suite; no test had to be written for this exercise.
- F1 was caught in: domain, unit (policy).
- F2 was caught in: domain, integration (PostgreSQL in Testcontainers), unit (policy). One wrong character in the shared window broke the reopen rule **and** auto-close – the boundary tests of HD-89, HD-105 and HD-116 (exactly 7 days allowed, +1 s rejected) are what catch it.
- F3 was caught only in: integration (PostgreSQL in Testcontainers), by 2 tests. No unit or domain test can see a missing `@Version` – this is why the Testcontainers tests of HD-111 and HD-119 are needed.
- The parameterised boundary cases (`P7D` vs `PT168H1S`, 2 previous reopens) are the cheapest place to catch these faults; the domain and integration tests confirm the effect on the real workflow.
- Limitation: three hand-picked faults, not a mutation-testing tool (PIT); a wider run is out of scope for this course project.

## Raw evidence

The summary lines and failing-test lines of each run are in `docs/evidence/fault-injection/` (`f1.txt`, `f2.txt`, `f3.txt`; full logs were kept locally in `/tmp`).
