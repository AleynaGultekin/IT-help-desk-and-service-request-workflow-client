# Acceptance tests (docs/specifications.md §4)

Real HTTP against the running app (`@SpringBootTest(webEnvironment = RANDOM_PORT)`), PostgreSQL in Testcontainers, the demo users
and a movable clock (`MutableClock`, `@Primary`) so the scenario times can be set. Base: `src/test/java/com/group9/helpdesk/acceptance/AcceptanceTestBase.java`.
Times are UTC. The optional demo users `technician2` (id 4) and `requester2` (id 5) exist only in the test properties (HD-145). The tests are written after the features, so they are expected to pass on the first run; a failure is a defect (`docs/defect-log.md`).

| Scenario | Test | Card | Owner | Result | Notes |
|---|---|---|---|---|---|
| 1 – Normal flow (create → resolve → close) | `Scenario1AcceptanceTest` (4 tests: normal flow, another technician, short note, versions from the answers) | HD-141, HD-145, HD-139 | Aleyna | ✅ passed (22 Dec) | Step 6 uses the auto-close branch (T10): there is no confirm transition yet, decision on 24 Dec. What can go wrong: another technician resolves → 403 and a 12-character note → 400 (both over HTTP since HD-145, with `technician2`). Versions are read from the repository (`versionOf`); since HD-139 the answers carry them too. |
| 2 – Reopen limit exceeded | `Scenario2AcceptanceTest` – `thirdReopenIsRejectedAndTheTicketStaysResolved` (steps 1–5: manager reopen counts, third reopen 409, status Resolved, count 2), `reopenOnTheLastSecondOfTheWindowIsAllowed`, `reopenOneSecondAfterTheWindowIsRejected` (SR-10, A7), `reopenWithoutAReasonIsRejected` (400, SR-13) | HD-144 | Sinem | ✅ passed (22 Dec, 4 tests) | A reopened ticket is Assigned, so the technician starts work again before resolving (not written in the spec, added to the test). Versions are read from the repository (`versionOf`); since HD-139 the answers carry them too. |
| 3 – Deadline missed, escalation, concurrent assignment | – | – | Esra (proposed) | – | Since HD-149 (#117) `EscalationJob` calls `Ticket.checkEscalation` every 5 minutes; the scenario 3 test should call the job directly (in the app the escalation can come up to 5 minutes after the deadline, AC3.2). |
| SR-3 / SR-4 – Requester reads only own tickets | `RequesterOwnTicketsAcceptanceTest.requesterReadsOwnTicketButAnotherRequesterGets403` | HD-142, HD-145 | Aleyna | ✅ passed (22 Dec) | Owner 200, `requester2` 403 with ProblemDetail, `technician2` and manager 200. |
