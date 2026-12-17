# CR-1 – Priority-based escalation: impact analysis

- **Status:** Approved by the client role-player on 17 Dec 2026 (answers and clarifications: `docs/elicitation/cr-1-answers-raw.md`); open points O1 – O3 closed
- **Source:** Assignment, Topic 4 change challenge: "add a priority-based escalation policy". The instructor did not issue a different change.
- **Requested for:** IT Unit Manager (client). The client role-player (Sümeyye Nur Genç) confirms the exact rules before implementation.
- **Owner of this analysis:** Sinem Tanrıver (requirements). Implementation owner: Esra Sepik (deadlines, escalation – TDD cycle #6).

## 1. Current rule (before the change)

| Item | Current behaviour | Where |
|---|---|---|
| Deadlines | First response / resolution per priority: Critical 1 h / 8 h, High 4 h / 24 h, Medium 8 h / 72 h, Low 24 h / 120 h (code: first response for all four priorities since HD-91; resolution deadlines not implemented) | SR-15, `DeadlineCalculator.responseDeadline` (HD-56, HD-79, HD-91) |
| Overdue | Overdue only strictly after the deadline, not exactly at it | SR-11, `DeadlineCalculator.isResponseOverdue` (HD-56) |
| Dashboard | Lists open and overdue tickets with their deadlines | SR-12 (not implemented yet) |
| Escalation | None – an overdue ticket is only listed as overdue | – |

## 2. Proposed change – first draft (superseded by section 7)

Starting point from the project plan, written before the client answered. **Kept for history; the agreed rules are in section 7.**

1. When a **High** or **Critical** ticket passes its first-response deadline without a response, the system escalates it to the IT Unit Manager and flags it on the dashboard.
2. For a **Critical** ticket, a second missed deadline (resolution) suggests reassigning it to another technician.
3. Medium and Low tickets are not escalated.
4. The time boundary follows the overdue rule: not escalated exactly at the deadline, escalated 1 second later (controlled `Clock`).

Open points are in `docs/elicitation/cr-1-questions.md`.

## 3. Affected requirements

| Requirement | Effect |
|---|---|
| UR-6 See overdue tickets | Extended: High and Critical tickets that miss a deadline are escalated to the IT Unit Manager |
| SR-11 Overdue | Stays as it is; escalation is built on top of "overdue" |
| SR-12 Dashboard | Changed: escalated tickets are flagged and counted |
| SR-15 Deadline values | Unchanged values; escalation uses them |
| New SR-21 | Escalation rule: High/Critical, active statuses, first-response or resolution deadline, strictly after, once per deadline type |
| New SR-22 | Escalation recorded in the history |
| New SR-23 | Dashboard list; reassignment suggested for a Critical ticket that misses both deadlines |
| New SR-24 | Flag stays until Resolved or manual removal |
| New SR-25 | New resolution deadline from the reopening time; the old one stays in the history |
| SR-15 | Note added: the resolution deadline is recalculated after a reopen |
| CR-2 (On Hold pause) | Interaction: if CR-2 is approved, escalation uses the effective time (On Hold time excluded) – plan, CR-2 |

## 4. Affected code and tests

| Item | Effect |
|---|---|
| `DeadlineCalculator` | New resolution deadline (SR-15) and an escalation check that takes the ticket (status, priority, createdAt, firstRespondedAt); existing methods unchanged |
| `DeadlineCalculatorTest` | Existing tests stay valid: `highPriorityResponseDeadlineIsFourHoursAfterCreation`, `highPriorityTicketIsOverdueOneSecondAfterResponseDeadline`, `highPriorityTicketIsNotOverdueExactlyAtResponseDeadline`, `criticalPriorityResponseDeadlineIsOneHourAfterCreation`, `mediumPriorityResponseDeadlineIsEightHoursAfterCreation`, `lowPriorityResponseDeadlineIsTwentyFourHoursAfterCreation` (HD-91). New boundary tests for escalation (TDD cycle #6, Esra). If the client changes when a ticket counts as overdue, the overdue tests must be revised and listed as replaced. |
| `Ticket` | Escalation flag and escalation history entries (E3, E4); `firstRespondedAt` from HD-77 |
| Dashboard endpoint (Esra, week 3) | Escalated flag and count |
| Notification | Only an on-screen flag; e-mail is out of scope (external e-mail integration deferred) |

## 5. Affected models and documents

- SRS: UR-6 statement, SR-14 and SR-15 notes, new SR-21 – SR-25, assumptions A8 – A10, change history (v1.1 – v1.1.3).
- UML: class diagram (escalation field or entity), use case (manager reviews escalated tickets, scheduler escalates). The state diagram does not change: escalation is a flag, not a status (A4, O2); the reopen transition gets a note for the new resolution deadline (SR-25).
- `docs/specifications.md`: scenario 3 (deadline missed) gets the escalation step.
- `docs/traceability.md`: rows for the new SRs.

## 6. Effort and risk

- Effort: about 2–3 days for Esra (TDD cycle #6 + dashboard flag), 0.5 day for requirements and UML (Sinem).
- Dependencies: the resolution part of E2 needs resolution deadlines (SR-15, not implemented yet); the first-response part needs `firstRespondedAt` (HD-77); the On Hold rule (E8) needs the ticket status.
- Risk: low – all rules confirmed by the client on 17 Dec (A1 – A10, O1 – O3, F1 – F3). SR-25 (reopen deadline) also touches the reopen transition (Sinem) and needs `resolvedAt` / reopen time (HD-77).

## 7. Decision (17 Dec 2026)

The client role-player (Sümeyye Nur Genç, IT Unit Manager) answered all 10 questions in writing (`docs/elicitation/cr-1-answers-raw.md`, A1 – A10). Agreed rules:

| # | Rule | Answer | Differs from the draft in section 2? |
|---|---|---|---|
| E1 | Only High and Critical tickets are escalated | A1 | No |
| E2 | A missed first-response **or** resolution deadline escalates the ticket | A2 | Yes – the draft escalated only on the first-response deadline |
| E3 | Escalation is a flag; the status does not change | A4 | – (was open) |
| E4 | The history records time, reason, missed deadline type and priority | A5 | – (was open) |
| E5 | No automatic reassignment: for a Critical ticket that misses a deadline again, the manager is notified and reassignment is suggested; the manager decides | A6 | Same as the draft |
| E6 | The flag stays until the ticket is resolved; the manager can remove it manually after review | A7 | – (was open) |
| E7 | Dashboard notification only (ticket ID, priority, reason, escalation time); no e-mail | A8 | Same as the draft |
| E8 | No escalation while On Hold; escalation is checked again when the ticket is active and the deadline is missed | A9 | – (was open) |
| E9 | Escalated only strictly after the deadline (exactly at the deadline: no) | A10 | Same as the draft |

New system requirements SR-21 – SR-24 in `docs/SRS.md` (v1.1). UR-6 extended.

### Open points – closed by the client's clarifications (17 Dec 2026)

| # | Point | Client's answer | Result |
|---|---|---|---|
| O1 | Critical tickets also to "the responsible senior IT team member" (A3) | IT Unit Manager only for now; no new role for this change; maybe a future improvement | Escalations go to the IT Unit Manager for both High and Critical. A senior role is recorded as a possible future change, not in scope |
| O2 | "keeps its current status, such as Open" (A4) | "Open" means any active status; status unchanged, separate Escalated flag | Matches SR-21 (escalation never changes the status) |
| O3 | On Hold and the deadline (A9) | To be handled in CR-2: On Hold time does not count; the remaining time continues when the ticket is active again; escalation applies if the adjusted deadline has passed | Until CR-2 is implemented, escalation uses the normal deadline and skips tickets while they are On Hold (E8). CR-2 decision updated in the change log |

### Team assumptions after Esra's review (17 Dec 2026)

| # | Point | Decision |
|---|---|---|
| R1 | Event or state? | Event: once escalated, the flag stays until Resolved or manual removal; a late first response does not remove it (from A7) |
| R2 | How often? | At most once per deadline type; a removed flag is not set again for the same deadline (A8 – confirmed by the client, F2) |
| R3 | Which statuses? | Only New, Assigned, In Progress (O2); not On Hold, Resolved, Closed, Cancelled |
| R4 | First response | Assignment by the manager (glossary, review 1 F3), stored as `firstRespondedAt` (HD-77) |
| R5 | Reopen | The old escalation does not come back; the reopened ticket gets a new resolution deadline from the reopening time, the old one stays in the history (A9, new SR-25 – confirmed by the client, F3). Missing the new deadline is a different deadline and can escalate again |
| R6 | "Second deadline" (SR-23) | A Critical ticket escalated for first response that then also misses its resolution deadline |

### Effect on existing tests

No existing test changes: escalation is built on top of `isResponseOverdue`, which keeps its strict boundary (E9). New tests come in TDD cycle #6 (Esra). The resolution deadline (SR-15) is not implemented yet, so the resolution part of E2 depends on it.
