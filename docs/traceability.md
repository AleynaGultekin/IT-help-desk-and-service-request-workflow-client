# Traceability Matrix

> Owner: Sinem Tanrıver. Status: **draft for SRS v1.0**, updated as cards are finished.
> Chain (project plan): Requirement → Jira card → test class / method → commit / PR → release tag.
> Requirements: `docs/SRS.md` v1.0 (baseline). Stories HD-1 – HD-6 are capabilities C1 – C6 (SRS section 2.1).
> Release tags: `v0.1` on `af63b82` (11 Dec 2026, HD-85, #50, `docs/releases/v0.1.md`); `v0.2` planned for 23 Dec.

Status: ✅ tested · 🟡 partly tested · ⏳ planned (no test yet)

## 1. User requirements

| UR | Capability / story | System requirements | Status |
| --- | --- | --- | --- |
| UR-1 Create a ticket | C1 / HD-1 | SR-1, SR-2 | 🟡 |
| UR-2 Follow own tickets | C1 / HD-1 | SR-3, SR-4 | ⏳ |
| UR-3 Set priority | C2 / HD-2 | SR-5, SR-6, SR-14 | ⏳ |
| UR-4 Assign a technician | C3 / HD-3, C4 / HD-4 | SR-7, SR-8, SR-19, SR-20 | 🟡 |
| UR-5 Reopen a resolved ticket | C4 / HD-4 | SR-9, SR-10, SR-13 | 🟡 |
| UR-6 See overdue tickets | C5 / HD-5, C6 / HD-6 | SR-11, SR-12, SR-14, SR-15 | 🟡 |
| UR-7 Resolve a ticket | C4 / HD-4 | SR-16, SR-19 | 🟡 |
| UR-8 Cancel or close a ticket | C4 / HD-4 | SR-17, SR-18 | ⏳ |

## 2. System requirements

| SR | Jira card | Test class / method | Commits | PR | Tag | Status |
| --- | --- | --- | --- | --- | --- | --- |
| SR-1 Create with status New + Clock time | HD-67 (domain), HD-78 (API) | `TicketCreationTest.newTicketHasStatusNewAndCreationTimeFromClock` | `6f52c23` (Red), `97cb311` (Green) | #38 | – | 🟡 – domain only; 201 from the API comes in HD-78 cycle 2 |
| SR-2 400 with invalid field names | HD-78 | `TicketControllerTest.blankTitleIsRejectedWith400AndFieldName` | `8d888ce` (Red), `8acc794` (Green) | #40 | – | 🟡 – blank title only; other required fields planned as a parameterised test |
| SR-3 Requester sees only own tickets | to open | – | – | – | – | ⏳ |
| SR-4 403 for another requester's ticket | to open | – | – | – | – | ⏳ |
| SR-5 Only manager sets priority | HD-122 (Esra, domain); endpoint card (Aleyna) | `TicketPriorityTest.managerSetsThePriorityOfANewTicket`, `technicianCannotChangeThePriority`, `requesterCannotChangeThePriority` | `8d9b3e2` / `2261674`, `de828ad` / `b0859ff`, guard `eea3aeb` | #89 | – | 🟡 – domain rule; the 403 from the API comes with the endpoint card |
| SR-6 Priority history | HD-122 (Esra) | `TicketPriorityTest.priorityChangeIsRecordedInTheHistory` | `3c4f697` / `20d1b86`, refactor `63802e7` | #89 | – | ✅ who, old and new value, time (stored with the ticket history, HD-111) |
| SR-7 Manager assigns, status Assigned | HD-69, HD-76 | `TicketTest.assignTechnicianSetsStatusAndAssignee`; `assignWithoutTechnicianIsRejectedAndStatusRemainsNew` (400), `assignOnResolvedTicketIsRejectedAndStatusRemainsResolved` (409) | `1427d6a` / `70f681d` (HD-69); `44926e0` / `d83dca5`, `6a5853f` / `b2f0a25` (HD-76) | #31, #56 | – | 🟡 – role check (only the manager assigns) and technician-only check not tested yet |
| SR-8 403 / 409 / 400 rules | HD-62 (decision table), HD-64 (TDD #1), HD-75 (TDD #2), HD-76, HD-105 (R1, R9) | `TicketTest.differentTechnicianCannotResolveTicketAndStatusRemainsInProgress` (403); `assignOnResolvedTicketIsRejectedAndStatusRemainsResolved`, `startOnTicketInProgressIsRejectedAndStatusRemainsInProgress`, `resolveFromAssignedIsRejectedAndStatusRemainsAssigned` (409); `assignWithoutTechnicianIsRejectedAndStatusRemainsNew` (400); `reopenOnTicketInProgressIsRejectedAndStatusRemainsInProgress` (409, reopen); `anotherRequesterCannotReopenAndStatusRemainsResolved`, `technicianCannotReopenAndStatusRemainsResolved`, `nullRequesterIdIsNeverTheOwner` (403, reopen) | `cfd1a4d` / `02a332b` (HD-64); `6a5853f` / `b2f0a25`, `72be216` / `4b3f230`, `7b749f5` / `b7df11d`, `44926e0` / `d83dca5`, refactor `2c15e5f` (HD-76); `f94659f` / `7ec8c2e` (HD-105 R1); `140f22f` / `318de18` (HD-105 R9) | #27 (table), #39, #56, #71 | – | 🟡 – domain exceptions only; HTTP mapping (403/409/400 as ProblemDetail) and the parameterised test over the decision table are planned |
| SR-9 Max 2 reopens | HD-55, HD-105 (R3) | `ReopenPolicyTest.canReopenOnlyBelowLimit` (0, 1 allowed; 2 rejected); `TicketTest.thirdReopenIsRejectedAndCountStaysTwo` | `5db6b39` (Red), `54245c9` (Green), `9bffcff` (Refactor); `b35fc67` / `37eb266` (HD-105) | #22, #71 | – | ✅ domain rule, used by `Ticket.reopen` (409) |
| SR-10 Reopen within 7 days | HD-89 (TDD #4), HD-105 (R4) | `ReopenPolicyTest.reopenIsAllowedOnlyWithinSevenDaysAfterResolution` (0 s and exactly 7 days allowed; 7 days + 1 s rejected); `TicketTest.reopenExactlySevenDaysAfterResolutionIsAccepted`, `reopenOneSecondAfterSevenDaysIsRejectedAndStatusRemainsResolved` | `81f2022` (Red), `5e597f2` (Green), `5601268` (Refactor); `8de232d` / `c7a04b5` (HD-105) | #54, #71 | – | ✅ domain rule, used by `Ticket.reopen` (409); HTTP endpoint not yet |
| SR-11 Overdue only after an unmet deadline | HD-56, HD-106 | `DeadlineCalculatorTest.highPriorityTicketIsOverdueOneSecondAfterResponseDeadline`, `…IsNotOverdueExactlyAtResponseDeadline`; `highPriorityTicketAnsweredBeforeDeadlineIsNotOverdueAfterDeadline`, `…AnsweredExactlyAtDeadlineIsNotOverdue`, `…AnsweredOneSecondLateIsOverdue` (HD-106) | `a0e4000` (Red), `dee5026` (Green), `49f46c3` (guard), `db0dd67` (Refactor); `1055a0b` / `7ba0a8f`, guard `7304a10` (HD-106) | #25, #72 | – | 🟡 – first response: overdue only if not answered by the deadline (HD-106); resolution overdue not implemented yet |
| SR-12 Dashboard (manager all, technician own) | C6 / HD-6 (Esra, week 3) | – | – | – | – | ⏳ |
| SR-13 Reopen reason + history | HD-105 (R2, R5, R6); history: HD-102, HD-113 (R8) | `TicketTest.reopenWithoutReasonIsRejectedAndStatusRemainsResolved` (null, "", "   " → 400), `reopenMovesTicketToAssignedKeepsAssigneeAndCountsTheReopen`, `emptyReasonOnTicketWithNoReopensLeftGives400Not409`; `reopenRecordsOneHistoryEntryWithUserReasonAndClockTime`, `rejectedReopenLeavesTheHistoryUnchanged` (HD-113) | `195da68` / `c16cee1` (R2), `8bb5bf0` / `ff37d2d` (R5), `3db9574` (R6); `05b3ec9` / `f412080`, `cabdc29` (R8, HD-113) | #71, #81 | – | ✅ domain rule – reason required, reopen to Assigned and one history entry with user, reason and time; HTTP endpoint not yet |
| SR-14 Default Medium, recalculation | to open (Esra) | – | – | – | – | ⏳ |
| SR-15 Deadline values per priority | HD-56, HD-79, HD-91, HD-107 | `DeadlineCalculatorTest.highPriorityResponseDeadlineIsFourHoursAfterCreation`, `criticalPriorityResponseDeadlineIsOneHourAfterCreation`, `mediumPriorityResponseDeadlineIsEightHoursAfterCreation`, `lowPriorityResponseDeadlineIsTwentyFourHoursAfterCreation` | `8988329` / `19baf7d` (HD-56), `2f601a7` / `8d6d8f7` (HD-79), `90c87c8` / `5b1fefd`, `fb0f6e9` / `52962df`, refactor `5d436aa` (HD-91); `b6d3fe7` / `ed0c9bc`, `7c7858c` / `7ca0a46`, `21e31f7` / `0e8fecc`, `594b52e` / `61dbf26`, refactor `fd57f40` (HD-107, resolution: 8 / 24 / 72 / 120 h) | #25, #42, #57, #76 | – | ✅ – first-response and resolution deadlines for all four priorities (calendar hours) |
| SR-16 Resolution note ≥ 20 + category | HD-75 (TDD #2, Aleyna), HD-76 | `TicketTest.noteShorterThan20CharactersIsRejectedAndStatusRemainsInProgress` (19 → rejected), `noteWith20CharactersResolvesTicketAndStoresNoteAndCategory` (20 → accepted), `noteWithOnlySpacesIsRejectedAndStatusRemainsInProgress`, `missingCategoryIsRejectedAndStatusRemainsInProgress` (null, "", "   ") | `9005f76` / `dcd8679`, `cd73b41` / `465f544`, refactor `577eecd` (HD-75); `8cbc9d3` / `2597be8`, `3182353` / `b710631` (HD-76) | #41, #56 | – | ✅ domain rule; not yet mapped to HTTP 400 |
| SR-17 Cancel only while New, with reason | to open | – | – | – | – | ⏳ |
| SR-18 Manager force close with reason | to open | – | – | – | – | ⏳ |
| SR-19 Only the assignee starts / holds / resumes / resolves | HD-70 (T4 start, supporting cycle), HD-64 (T7 by another technician → 403, TDD #1), HD-123 (T5 hold, T6 resume) | `TicketTest.assignedTechnicianStartsWorkAndStatusChangesToInProgress` (happy path), `differentTechnicianCannotResolveTicketAndStatusRemainsInProgress` (403 on resolve), `TicketHoldTest.onlyTheAssigneeCanPutATicketOnHold`, `onlyTheAssigneeCanResumeATicket` (403, null user too), `assigneePutsAnInProgressTicketOnHoldWithOneHistoryEntry`, `assigneeResumesAnOnHoldTicketWithOneHistoryEntry` | `8b6b775` / `8d5f618` (HD-70), `cfd1a4d` / `02a332b` (HD-64), `6180c29` / `65602dd`, `7df44c5` / `1e1df19` (HD-123) | #35, #39, #88 | – | 🟡 – resolve, hold and resume covered; start by another technician not tested yet |
| SR-20 Concurrent updates → second gets 409 | HD-111 (persistence, `@Version`); HTTP 409 in the endpoint card | `TicketRepositoryTest.secondConcurrentChangeIsRejectedAndTheFirstOneIsKept` (second save of an outdated copy → `OptimisticLockingFailureException`, first assignment kept; PostgreSQL in Testcontainers) | `170514d` (Red), `4ec3829` (Green) | #78 | – | 🟡 – persistence level only; 409 (ProblemDetail) and the two-managers API test (scenario 3) come with the endpoints |
| SR-21 Escalate High/Critical strictly after a missed deadline (CR-1) | HD-112 (TDD #6 part 1, Esra), HD-115 (part 2a, Esra) | `EscalationPolicyTest` – first response: `unansweredHighTicketIsEscalatedOneSecondAfterFirstResponseDeadline`, `unansweredMediumTicketIsNotEscalatedAfterFirstResponseDeadline`, `cancelledHighTicketIsNotEscalatedAfterFirstResponseDeadline`, `unansweredHighTicketIsNotEscalatedExactlyAtFirstResponseDeadline`, `unansweredCriticalTicketIsEscalatedOneSecondAfterFirstResponseDeadline`, `highTicketAssignedBeforeTheDeadlineIsNotEscalated`, `highTicketOnHoldIsNotEscalatedForALateFirstResponse`; resolution: `highTicketInProgressIsEscalatedOneSecondAfterResolutionDeadline`, `highTicketOnHoldIsNotEscalatedAfterResolutionDeadline`, `mediumTicketInProgressIsNotEscalatedAfterResolutionDeadline`, `resolvedHighTicketIsNotEscalatedAfterResolutionDeadline`, `highTicketIsNotEscalatedExactlyAtResolutionDeadline`, `criticalTicketIsEscalatedOneSecondAfterResolutionDeadline` | `f65e26b` / `e5f1aee`, `9508486` / `8573683`, `d5bfce2` / `d7a0fbd`, guard `2446091`, refactor `f23725d` (HD-112); `aec2c9b` / `29a3077`, `6cd9825` / `d3b9054`, `1a5cd19` / `6b9481c`, `91e5334` / `d47d759`, guard `b4aea44`, refactor `e4da0c2`, test `db3db77` (HD-115) | #80, #83 | – | 🟡 – decision only (`EscalationPolicy`); the escalation flag on `Ticket` comes with part 2b |
| SR-22 Escalation recorded in history (CR-1) | Escalation card (Esra) | planned | – | – | – | ⏳ |
| SR-23 Escalated tickets on the dashboard, reassignment suggested (CR-1) | Dashboard card (Esra) | planned | – | – | – | ⏳ |
| SR-24 Escalation ends at Resolved or manual removal (CR-1) | HD-115 (guard), part 2b (Esra) | `EscalationPolicyTest.lateFirstResponseDoesNotRemoveTheFirstResponseEscalation` (a late first response does not end it), `resolvedHighTicketIsNotEscalatedAfterResolutionDeadline` | guard `b4aea44` (HD-115) | #83 | – | 🟡 – the flag that stays until Resolved and the manual removal by the manager come with part 2b |
| SR-25 New resolution deadline after reopen (CR-1) | HD-127 (Sinem) | `TicketReopenDeadlineTest` (5 tests), `TicketTest` R8 | Red `9650fcc` / Green `c7a8d13`, Red `d33af97` / Green `7ba6f8c` | #93 | – | 🟡 – new deadline and history entry done; escalation after the new deadline follows HD-124 |
| SR-26 Auto-close 7 days after the latest resolution (A2, T10) | HD-116 (TDD #7), HD-119 (nightly job) | `TicketAutoCloseTest.resolvedTicketIsClosedOneSecondAfterSevenDaysWithASystemHistoryEntry`, `resolvedTicketStaysResolvedExactlySevenDaysAfterResolution` (boundary shared with SR-10), `reopenedTicketIsNotClosedEvenIfItsOldResolutionIsMoreThanSevenDaysAgo`, `ticketThatWasNeverResolvedIsNotClosed`, `sevenDaysCountFromTheLatestResolution`; `AutoCloseJobTest.resolvedTicketOlderThanSevenDaysIsClosedAndStoredByTheJob`, `jobClosesOnlyTheTicketsWhoseWindowIsOver`, `jobIsScheduledByTheApplication`, `ticketChangedByAnotherUserIsSkippedAndTheOtherTicketsAreStillClosed` (PostgreSQL in Testcontainers) | `6cb2b74` / `f856cea`, `612fb54` / `f9dd6af`, `be15c52` / `0ffa722`, test `689ec41`, refactor `304c9e9`; `5a10538` / `ae25922`, test `43f4fcc`, `eb674e0` / `9aee0a5`, `267931f` / `d8af1e8`, test `551cc8a` (HD-119) | #85, #87, #90 | – | ✅ domain rule and nightly job (02:00 UTC) |

## 3. Non-functional requirements

| NFR | Jira card | Verification | Evidence | Status |
| --- | --- | --- | --- | --- |
| NFR-1 Dashboard p95 < 500 ms | C6 / HD-6, week 3 measurement (Esra) | Load test, 5,000 tickets, 20 concurrent requests | – | ⏳ |
| NFR-2 403 for every unauthorised transition | HD-62 (table), parameterised test later | One test over every cell of the decision table | – | ⏳ |
| NFR-3 Usability, 4 of 5 users in 2 min | Week 5 (Sinem) | Task card with students from another group | – | ⏳ |
| NFR-4 Health UP within 60 s | HD-12 (Compose), HD-68 (Dockerfile); measurement week 3 (Esra) | Clean machine, README steps | – | ⏳ |
| NFR-5 Create ≤ 1 s (p95) | with the ticket creation API | Testcontainers integration test | – | ⏳ |
| NFR-6 List ≤ 1 s (p95) | to open | Testcontainers integration test | – | ⏳ |
| NFR-7 BCrypt passwords | HD-93 (#60) | `DemoUsersTest.requesterLogsInWithHttpBasicAndCreatesTicket` (login checked against the hash from `DemoUsersConfig` – bcrypt via the delegating encoder, the default `{bcrypt}` prefix), `wrongPasswordIsUnauthorized` (401) | `c402c14` (Red), `21fd88d` (Green), guard `a16e711`, PR #60 | 🟡 – demo users only; no test checks the stored hash format; real users come later |
| NFR-8 401 without credentials | HD-93 (#60) | `TicketSecurityTest.createTicketWithoutLoginIsUnauthorized`, `DemoUsersTest.wrongPasswordIsUnauthorized`; full context with Testcontainers: `HealthEndpointTest.infoEndpointNeedsLogin` | guard tests `55193fc`, `82cb5d1`, `a16e711`, PR #60 | ✅ |
| NFR-9 Injectable Clock | HD-9 | `HelpdeskApplicationTests.contextLoadsAndProvidesUtcClock`; every time test uses `Clock.fixed` | `987d751`, PR #3 | ✅ |
| NFR-10 80% domain coverage (JaCoCo) | JaCoCo card (Esra) | JaCoCo report in CI | – | ⏳ |

## 4. Summary (19 Dec 2026)

- System requirements: 7 ✅, 11 🟡, 8 ⏳ of 26 (SR-25 🟡 with HD-127, #93; 17 Dec 2026: SR-10 done in HD-89; SR-8 and SR-16 updated in HD-97; SR-21 – SR-25 added by CR-1; HD-105: SR-9 and SR-10 used by `Ticket.reopen`, SR-8 reopen 409. 19 Dec 2026: SR-20 🟡 with HD-111 (optimistic locking, #78); SR-13 ✅ with HD-113 (history, R8); SR-15 ✅ with HD-107 (resolution deadlines); SR-11 updated with HD-106; HD-116: SR-26 added (🟡), ✅ with the nightly job in HD-119 (#87, #90); SR-5 🟡 and SR-6 ✅ with HD-122 (#89); SR-21 and SR-24 🟡 with HD-112 (#80) and HD-115 (#83) – escalation decision in `EscalationPolicy`, the flag in `Ticket` comes with part 2b).
- Non-functional requirements: 2 ✅, 1 🟡, 7 ⏳ of 10 (19 Dec 2026: NFR-8 ✅ and NFR-7 🟡 after HD-93).
- Fault injection (HD-125, 19 Dec 2026, `docs/fault-injection.md`): F1 reopen limit (SR-9) caught by 2 tests, F2 7-day boundary (SR-10, SR-26) by 4 tests, F3 optimistic lock (SR-20) by 2 tests (database level only); all restored, suite green.
- Cards still to open: SR-3, SR-4, null priority = Medium (SR-14), cancel and force close (SR-17, SR-18), ticket list (NFR-6).

## 5. Merge titles with placeholders (team decision D15, 17 Dec 2026)

Six merge commits on `main` were made in the web UI with a placeholder or without the D4 format instead of the PR number (the last three found by Aleyna in her review of #81). `main` is protected, so the titles are not rewritten; the real numbers are recorded here (checked with the GitHub API, 19 Dec 2026). Since D15 all merges use `gh pr merge <N> --merge --subject "HD-xx: Merge pull request #N – <title>"`.

| Merge commit | Title says | Real PR |
|---|---|---|
| `b788804` | HD-77: Merge pull request #… | **#64** – assign() and resolve() record their times from the Clock |
| `1f0d427` | HD-92: Merge pull request #NN | **#55** – sequence diagrams for create and reopen ticket |
| `156aee4` | HD-108: Merge pull request #<no> | **#73** – Scenario 3 with escalation and acceptance criteria (CR-1); CR-3 proposed |
| `9b346f0` | HD-67: Merge pull request #<no> – Ticket.create with createdAt (SR-1). | **#38** – Ticket.create factory with createdAt from Clock (SR-1) |
| `616411a` | HD-93: Merge main into HD-93 (keep both AI usage rows) – no PR number | **#60** – Spring Security roles, demo users for REQUESTER, TECHNICIAN and MANAGER |
| `2e0a230` | Merge pull request #46 from AleynaGultekin/HD-83-working-agreement-update – GitHub default title | **#46** – Update working agreement after the 10 Dec meeting |
