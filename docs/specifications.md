# Specifications and Scenarios

> Owner: Sinem Tanrıver. Part of SRS v1.0 (`docs/SRS.md`, section 10).
> Inputs: SRS v1.0 (UR-1 – UR-8, SR-1 – SR-20), the decision table `docs/transition-permissions-draft.md`, project plan rules.
> All times come from the injected `Clock` (NFR-9). Times in examples are UTC.

## 1. Form-based specification: Change ticket status

| Field | Value |
| --- | --- |
| Function | Change ticket status |
| Description | Moves a ticket from its current status to a target status, if the actor is allowed to and the business rules are met. Covers T1 – T16 of the decision table; reopen (T12) is specified in detail in section 2. |
| Inputs | Ticket id; target status; the authenticated user (id and role); extra data for some transitions: assignee id (T1, T3, T15, T16), resolution note and category (T7), reason (T2, T11, T12). |
| Source | A request from a requester, technician or manager; the scheduler for auto-close (T10). |
| Outputs | Success: the updated ticket (status, assignee, timestamps). Failure: HTTP 400, 403 or 409 with a message; nothing changes. |
| Destination | The caller; the ticket history. |
| Action | 1. **403** if the actor has no ✅ row with this target status in the decision table, or lacks the required relation (requester not the owner, technician not the assignee) – SR-8, SR-19. 2. **409** if the transition is not valid from the current status – SR-8. 3. **400** if required input is missing or invalid: resolution note under 20 characters or no category (SR-16), empty reason (SR-13, SR-17, SR-18). 4. **409** if a business rule on the ticket's state fails (reopen limit or window – section 2). 5. Otherwise set the new status and the related fields: assignee and first-response time on assignment (glossary "First response"), resolution time on Resolved. 6. Record the change in the history with the user, the reason (if any) and the `Clock` time. |
| Requires | The decision table; `Clock`; the ticket's version number for concurrent updates (SR-20). |
| Pre-condition | The user is authenticated (otherwise 401, NFR-8). The ticket exists. |
| Post-condition | Success: status = target status, one new history entry. Failure: status, fields and history unchanged. |
| Side effects | Assignment meets the first-response deadline (SR-11). A priority change recalculates both deadlines (SR-14). |
| Requirements | SR-7, SR-8, SR-11, SR-16 – SR-20; NFR-2 |

## 2. Form-based specification: Reopen ticket

| Field | Value |
| --- | --- |
| Function | Reopen ticket (T12) |
| Description | Moves a Resolved ticket back to Assigned because the problem is not solved. |
| Inputs | Ticket id; reason (text); the authenticated user. |
| Source | The requester who owns the ticket, or the IT Unit Manager. |
| Outputs | Success: the ticket with status Assigned and the new reopen count. Failure: HTTP 400, 403 or 409; nothing changes. |
| Destination | The caller; the ticket history. |
| Action | Checks in this order (team decision, same order as section 1): 1. **403** if the user is neither the owner nor the manager. 2. **409** if the status is not Resolved. 3. **400** if the reason is empty (SR-13). 4. **409** if the ticket has already been reopened twice (SR-9). 5. **409** if `now > resolvedAt + 7 days` (SR-10) – exactly 7 days is still allowed. 6. Otherwise set the status to Assigned (the previous assignee stays assigned), add 1 to the reopen count, set a new resolution deadline from the reopening time (SR-25, CR-1; the old deadline stays in the history) and record the reopen in the history with the user, the reason and the `Clock` time (SR-13). |
| Requires | `ReopenPolicy` (limit of 2, 7-day window), `Clock`, `resolvedAt` from the latest resolution (HD-77), resolution time per priority (SR-15). |
| Pre-condition | Status is Resolved; `resolvedAt` is set. |
| Post-condition | Success: status Assigned, reopen count + 1, new resolution deadline, one history entry. Failure: everything unchanged. |
| Side effects | After the next resolution, the 7-day window starts again from the new `resolvedAt` (assumption, see scenario 2). |
| Requirements | UR-5; SR-8, SR-9, SR-10, SR-13, SR-25 |

### 2.1 Planned test cases for `Ticket.reopen` (TDD, Sinem – after HD-77)

Domain tests on `Ticket.reopen(userId, reason, clock)` with a fixed `Clock` (same style as `create`, `assign` and `resolve`, HD-67, HD-77); each rejected case also checks that status, reopen count and deadlines did not change. The first cycle starts with a stub `reopen` that does nothing, so every Red fails on an assertion (`docs/kanban-policies.md`).

| # | Given | When | Then | Rule | Depends on |
|---|---|---|---|---|---|
| R1 | Ticket In Progress | reopen with a valid reason | `InvalidTicketStateException` (409), status stays In Progress | SR-8 | – |
| R2 | Ticket Resolved | reopen with reason `null`, `""`, `"   "` (parameterised) | `InvalidTicketInputException` (400), status stays Resolved | SR-13 | – |
| R3 | Ticket Resolved, already reopened twice | reopen with a valid reason | `InvalidTicketStateException` (409), count stays 2 | SR-9 (`ReopenPolicy.canReopen`, HD-55) | – |
| R4 | Ticket resolved at T | reopen at T + 7 days, and at T + 7 days + 1 s | first succeeds, second → `InvalidTicketStateException` (409) | SR-10 (`ReopenPolicy.isWithinReopenWindow`, HD-89) | HD-77 (`resolvedAt`) |
| R5 | Ticket Resolved, reopen count 0, assignee 2 | reopen by the owner with a valid reason | status Assigned, assignee still 2, reopen count 1 | SR-13, T12 | – |
| R6 | Same as R5, check order | empty reason **and** limit used up | 400, not 409 (input is checked before history rules) | SR-8, section 2 order | – |
| R7 | High ticket resolved, reopened at R | reopen succeeds | new resolution deadline = R + 24 h; the old deadline is kept in the history | SR-25 | resolution deadlines (Esra) |
| R8 | Reopen succeeds | – | one history entry with user, reason and time | SR-13 | ticket history (HD-102) |
| R9 | User is neither the owner nor the manager | reopen | `TransitionNotPermittedException` (403) | SR-8 | `requesterId` from the logged-in user and the user's role passed to `reopen` (HD-101); HD-93 checks roles only at HTTP level |

R1 – R6 can start as soon as HD-77 is merged (R4 needs `resolvedAt`). R7 – R9 wait for the cards in the last column.

Note on R5 and CR-3: after a reopen the ticket is Assigned again and counts as active for its technician. The project plan assumes reopened tickets are exempt from the 5-ticket limit (CR-3, Aleyna); this is decided in CR-3, and R5 must not check the technician limit.

## 3. Decision table

The transition decision table (role × current status × target status) is kept in `docs/transition-permissions-draft.md` (owner Aleyna). It drives the parameterised permission test (NFR-2, SR-8).

## 4. Scenarios

### Scenario 1 – Normal flow (create → resolve → close)

| Part | Description |
| --- | --- |
| Initial state | Requester Ayşe, Technician Mert and Manager Deniz exist. |
| Normal flow | 1. Mon 10:00 – Ayşe creates a ticket "Projector in B-204 does not turn on" → status New; deadlines calculated as Medium until a priority is set (SR-1, SR-14). 2. 10:20 – Deniz sets the priority to High → deadlines recalculated from 10:00: first response 14:00, resolution Tue 10:00 (SR-15). 3. 11:00 – Deniz assigns Mert → status Assigned; first response met (11:00 ≤ 14:00). 4. 11:30 – Mert starts work → In Progress. 5. Tue 09:00 – Mert resolves with the note "Replaced the lamp; tested with a laptop" and category "Hardware" → Resolved before the 10:00 deadline. 6. Tue 12:00 – Ayşe confirms → Closed. |
| What can go wrong | At step 5 a note of 12 characters → 400, status stays In Progress (SR-16). At step 5 another technician tries to resolve → 403 (SR-19). At step 6 Ayşe does nothing → the ticket auto-closes at 09:00:01 on the following Tuesday, 7 days after resolution (T10). |
| Final state | Closed; the history contains every step with user and time; the ticket was never overdue. |

### Scenario 2 – Reopen limit exceeded

| Part | Description |
| --- | --- |
| Initial state | A ticket owned by Ayşe, assigned to Mert, resolved on 1 Dec 10:00, reopen count 0. |
| Normal flow | 1. 2 Dec – Ayşe reopens with the reason "Wi-Fi drops again" → Assigned, count 1. 2. 3 Dec – Mert starts work again (a reopened ticket is Assigned, so it has to be started first) and resolves at 10:00. 3. 4 Dec – Deniz (manager) reopens with a reason → Assigned, count 2 (manager reopens count, SR-9). 4. 5 Dec – Mert starts work again and resolves at 10:00. 5. 6 Dec – Ayşe tries a third reopen → **409**, status stays Resolved, count stays 2. |
| What can go wrong | Reopen without a reason → 400 (SR-13). Window: after step 2 (count 1, resolved 3 Dec 10:00), a reopen on 10 Dec 10:00:00 is still allowed, on 10 Dec 10:00:01 → 409 (SR-10). At step 5 the window does not matter: the limit is checked first (section 2, step 4), so any third reopen gets 409 because of SR-9. |
| Final state | Resolved; auto-close at 12 Dec 10:00:01 (T10). Ayşe must open a new ticket if the problem comes back. |
| Rule | The 7-day window counts from the latest resolution – confirmed by the client on 17 Dec 2026 (A7, `docs/elicitation/a7-a10-answers-raw.md`). |

### Scenario 3 – Deadline missed, escalation and concurrent assignment (revised after CR-1)

| Part | Description |
| --- | --- |
| Initial state | A **High** ticket created at 09:00 → first-response deadline 13:00, resolution deadline 09:00 the next day (SR-15). Managers Deniz and Ece are both logged in. Nobody has assigned the ticket. |
| Normal flow | 1. 13:00:00 – the ticket is **not** overdue and **not** escalated yet (SR-11, SR-21, E9). 2. 13:00:01 – the ticket is overdue and **escalated**: the Escalated flag is set, the status stays New (E3), the history records time, reason "first-response deadline missed", deadline type and priority (SR-22), and the manager's dashboard lists it with ticket ID, priority, reason and escalation time (SR-23). 3. 13:30 – Deniz and Ece assign it at the same moment, Deniz to Mert and Ece to Selin. Both requests read version 1. Deniz's update is saved first (version 2) → Assigned to Mert. Ece's update fails → **409** and nothing changes (SR-20). 4. The escalation flag stays after the late assignment (SR-24, R1). |
| What can go wrong | Ece retries after reloading → it becomes a reassignment (T3), allowed for a manager. The ticket is assigned and then put On Hold before its resolution deadline (09:00 the next day) → no escalation while On Hold (E8). (A ticket cannot be On Hold before its first response: On Hold is reached only from In Progress, T5, and assignment is the first response.) The ticket is **Critical** and also misses its resolution deadline → the dashboard suggests reassignment; the system does not reassign (SR-23, E5). A Medium or Low ticket in the same situation is overdue but never escalated (E1). |
| Final state | Assigned to Mert; escalated (first response); exactly one assignment entry and one escalation entry in the history; the first-response deadline stays recorded as missed (assigned at 13:30 > 13:00). |

**Revision (CR-1, 17 Dec 2026):** the baseline version used a **Medium** ticket (deadline 17:00) and had no escalation step. Medium tickets are never escalated (E1), so the scenario now uses a High ticket; the concurrent assignment part is unchanged.

#### Acceptance criteria (Given – When – Then)

- **AC3.1** Given a High ticket created at 09:00 and not assigned, when the clock is exactly 13:00:00, then the ticket is neither overdue nor escalated.
- **AC3.2** Given the same ticket, when the clock is 13:00:01, then the ticket is overdue and escalated, its status is still New, and one escalation entry is in the history with the deadline type "first response" as the new value and the priority High as the reason (D16). In the running application the escalation is recorded by the scheduled `EscalationJob`, which runs every 5 minutes (HD-149), so the entry appears at most 5 minutes after the deadline; the acceptance test calls the job directly.
- **AC3.3** Given an escalated ticket, when the IT Unit Manager opens the dashboard, then the ticket is listed with ticket ID, priority, escalation reason and escalation time. The escalation reason is the missed deadline type (FIRST_RESPONSE or RESOLUTION, D16), and the time shown is the latest escalation if the ticket was escalated twice (HD-152, AC4).
- **AC3.4** Given two managers who both read version 1 of the ticket, when both assign it at the same time, then exactly one assignment is saved and the other request gets 409 and changes nothing.
- **AC3.5** Given an escalated ticket, when it is assigned after the deadline, then it stays escalated until it is resolved or the manager removes the flag.
- **AC3.6** Given a High ticket that is On Hold, when the clock is 09:00:01 the next day (after its resolution deadline), then it is not escalated. Since CR-2 (HD-157, 24 Dec 2026) the resolution deadline itself also pauses while On Hold, so after the resume only the remaining time counts and the ticket is escalated only after the adjusted deadline (`TicketOnHoldPauseTest.highTicketPastTheOriginalButNotTheAdjustedDeadlineIsNotEscalated`); E8 still skips On Hold tickets.

These criteria are automated at API level in `Scenario3AcceptanceTest` (HD-161, 24 Dec 2026), AC3.3 (reason and latest escalation time on the dashboard) with HD-152 (#131, D30). Dependencies (all done by 24 Dec 2026): AC3.2 – ticket history (HD-102); AC3.3 – dashboard (SR-12, HD-132); AC3.6 – resolution deadlines (SR-15) and the On Hold pause (CR-2, HD-157).

