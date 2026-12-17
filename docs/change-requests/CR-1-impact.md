# CR-1 – Priority-based escalation: impact analysis

- **Status:** Approved by the client role-player on 17 Dec 2026 (answers and clarifications: `docs/elicitation/cr-1-answers-raw.md`); open points O1 – O3 closed
- **Source:** Assignment, Topic 4 change challenge: "add a priority-based escalation policy". The instructor did not issue a different change.
- **Requested for:** IT Unit Manager (client). The client role-player (Sümeyye Nur Genç) confirms the exact rules before implementation.
- **Owner of this analysis:** Sinem Tanrıver (requirements). Implementation owner: Esra Sepik (deadlines, escalation – TDD cycle #6).

## 1. Current rule (before the change)

| Item | Current behaviour | Where |
|---|---|---|
| Deadlines | First response / resolution per priority: Critical 1 h / 8 h, High 4 h / 24 h, Medium 8 h / 72 h, Low 24 h / 120 h (code: High and Critical first response only) | SR-15, `DeadlineCalculator.responseDeadline` (HD-56, HD-79) |
| Overdue | Overdue only strictly after the deadline, not exactly at it | SR-11, `DeadlineCalculator.isResponseOverdue` (HD-56) |
| Dashboard | Lists open and overdue tickets with their deadlines | SR-12 (not implemented yet) |
| Escalation | None – an overdue ticket is only listed as overdue | – |

## 2. Proposed change (draft – to be confirmed by the client)

Starting point from the project plan, **not yet agreed with the client**:

1. When a **High** or **Critical** ticket passes its first-response deadline without a response, the system escalates it to the IT Unit Manager and flags it on the dashboard.
2. For a **Critical** ticket, a second missed deadline (resolution) suggests reassigning it to another technician.
3. Medium and Low tickets are not escalated.
4. The time boundary follows the overdue rule: not escalated exactly at the deadline, escalated 1 second later (controlled `Clock`).

Open points are in `docs/elicitation/cr-1-questions.md`.

## 3. Affected requirements

| Requirement | Effect |
|---|---|
| UR-6 See overdue tickets | Extended: the manager also sees escalated tickets |
| SR-11 Overdue | Stays as it is; escalation is built on top of "overdue" |
| SR-12 Dashboard | Changed: escalated tickets are flagged and counted |
| SR-15 Deadline values | Unchanged values; escalation uses them |
| New SR-21, SR-22 (draft) | Escalation rule per priority; reassignment suggestion for Critical |
| CR-2 (On Hold pause) | Interaction: if CR-2 is approved, escalation uses the effective time (On Hold time excluded) – plan, CR-2 |

## 4. Affected code and tests

| Item | Effect |
|---|---|
| `DeadlineCalculator` | New check (e.g. `isEscalated` / `shouldEscalate`) based on priority and overdue; existing methods unchanged |
| `DeadlineCalculatorTest` | Existing tests stay valid: `highPriorityResponseDeadlineIsFourHoursAfterCreation`, `highPriorityTicketIsOverdueOneSecondAfterResponseDeadline`, `highPriorityTicketIsNotOverdueExactlyAtResponseDeadline`, `criticalPriorityResponseDeadlineIsOneHourAfterCreation`. New boundary tests for escalation (TDD cycle #6, Esra). If the client changes when a ticket counts as overdue, the overdue tests must be revised and listed as replaced. |
| `Ticket` | Possibly an `escalatedAt` field and a history entry (depends on Q4, Q5) |
| Dashboard endpoint (Esra, week 3) | Escalated flag and count |
| Notification | Only an on-screen flag; e-mail is out of scope (external e-mail integration deferred) |

## 5. Affected models and documents

- SRS: UR-6 statement, SR-12, new SR-21 / SR-22, change history (v1.1).
- UML: class diagram (escalation field or entity), use case (manager reviews escalated tickets, scheduler escalates). The state diagram only changes if escalation becomes a status (Q4).
- `docs/specifications.md`: scenario 3 (deadline missed) gets the escalation step.
- `docs/traceability.md`: rows for the new SRs.

## 6. Effort and risk

- Effort: about 2–3 days for Esra (TDD cycle #6 + dashboard flag), 0.5 day for requirements and UML (Sinem).
- Risk: the rules are not confirmed yet (R1 – unclear client rules). Mitigation: questions to the client before coding; no code before the decision.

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

### Effect on existing tests

No existing test changes: escalation is built on top of `isResponseOverdue`, which keeps its strict boundary (E9). New tests come in TDD cycle #6 (Esra). The resolution deadline (SR-15) is not implemented yet, so the resolution part of E2 depends on it.
