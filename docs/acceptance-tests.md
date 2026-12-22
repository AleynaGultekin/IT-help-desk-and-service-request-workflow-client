# Acceptance tests (docs/specifications.md §4)

Real HTTP against the running app (`@SpringBootTest(webEnvironment = RANDOM_PORT)`), PostgreSQL in Testcontainers, the demo users
and a movable clock (`MutableClock`, `@Primary`) so the scenario times can be set. Base: `src/test/java/com/group9/helpdesk/acceptance/AcceptanceTestBase.java`.
Times are UTC. The tests are written after the features, so they are expected to pass on the first run; a failure is a defect (`docs/defect-log.md`).

| Scenario | Test | Card | Owner | Result | Notes |
|---|---|---|---|---|---|
| 1 – Normal flow (create → resolve → close) | `Scenario1AcceptanceTest.normalFlowFromCreationToAutoClose` | HD-141 | Aleyna | ✅ passed (22 Dec) | Step 6 uses the auto-close branch (T10): there is no confirm transition yet, decision on 24 Dec. "Another technician resolves → 403" is covered in the domain (HD-123) and the service (HD-134 guard test), not here: there is only one technician demo user. Versions are read from the repository until HD-139. |
| 2 – Reopen limit exceeded | – | – | Sinem (proposed) | – | |
| 3 – Deadline missed, escalation, concurrent assignment | – | – | Esra (proposed) | – | Open question: `Ticket.checkEscalation` is not called in src/main yet (AC3.2, AC3.3). |
