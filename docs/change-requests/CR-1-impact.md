# CR-1 – Priority-based escalation: impact analysis

- **Status:** Proposed – rules open (17 Dec 2026)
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

## 7. Decision

Pending – to be filled after the client role-player answers (date, who, which options).
