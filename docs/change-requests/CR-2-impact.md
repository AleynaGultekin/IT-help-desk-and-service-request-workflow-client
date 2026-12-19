# CR-2 – On Hold pauses the deadlines: impact analysis

- **Status:** Draft by Esra Sepik (19 Dec 2026) for the CR-2 pair session on 24 Dec (Esra + Sinem, TDD cycle #9, D19). To be reviewed by Sinem (requirements owner).
- **Source:** Client role-player, requirements review 2 (G1); confirmed while clarifying CR-1 (O3) and in follow-up F1 on 17 Dec 2026 – see `docs/change-log.md`.
- **Requested for:** IT Unit Manager (client): waiting for the requester or a spare part should not count against the technician (R1).

## 1. Current rule (before the change)

- Deadlines are calendar hours from the creation time (SR-15); after a reopen the resolution deadline starts at the reopening time (SR-25). On Hold does **not** pause them (A5).
- Code: `DeadlineCalculator` – `responseDeadline`, `resolutionDeadline`, `isResponseOverdue` (2 and 3 arguments), `isResolutionOverdue` (HD-56, HD-79, HD-91, HD-106, HD-107, HD-115).
- Escalation (`EscalationPolicy`, HD-112 / HD-115) uses these methods and skips On Hold tickets through the status allow list (SR-21, E8 – interim rule O3 until CR-2).

## 2. Requested change

- Time spent On Hold does not count; the remaining time continues when the ticket is active again (O3).
- Both the first-response and the resolution deadline pause (F1).
- Escalation uses the adjusted deadline (O3).

## 3. Findings from the code (19 Dec 2026)

| # | Finding | Consequence |
|---|---|---|
| F-a | A ticket can only be On Hold after In Progress (T5), and In Progress needs an assignment, which is the first response (SR-21, CR-1 R4). | The **first-response deadline can never be paused in practice**: it is met or missed before the ticket can be On Hold. CR-2 only changes the **resolution deadline**. Suggest one sentence in SR-15 / the CR-2 SR so F1 stays true but nobody writes a test for an impossible case. |
| F-b | `Ticket` has no `hold()` / `resume()` yet (T5, T6, SR-19 – only the assignee). | Prerequisite for CR-2: without the transitions nothing can be paused. Either a card before 24 Dec or the first part of the pair session. Both transitions record a status entry in the history (`changeStatus`, HD-102). |
| F-c | `Ticket` stores no On Hold times. | New fields, e.g. `onHoldSince` (null while active) and `totalOnHold` (time On Hold so far), and a Flyway migration **V5** (V4 is taken by HD-120: `requester_id` NOT NULL; changed on 19 Dec after Sinem's review on the HD-120 PR). |
| F-d | After a reopen the resolution deadline starts again (SR-25, A10). | On Hold time **before** the reopen must not move the new deadline → `totalOnHold` restarts at zero on reopen. |
| F-e | SR-14: while a ticket has no priority, its deadlines are calculated as for **Medium**. `DeadlineCalculator` throws on a null priority today (switch). | Not CR-2 itself, but the same code: the overdue query / dashboard (D18) must use Medium for a ticket without priority. `EscalationPolicy` (null → not escalated) is already consistent, because Medium is never escalated (E1). Kept out of CR-2; noted for the overdue query / dashboard card. |

## 4. Proposed design (to agree on 24 Dec)

- `DeadlineCalculator`: new `resolutionDeadline(priority, start, paused)`; the existing `resolutionDeadline(priority, createdAt)` stays and means "no pause" (`Duration.ZERO`). `isResolutionOverdue` gets the same extra parameter.
- `Ticket` knows how long it has been paused so far: `totalOnHold` plus, while On Hold, the time since `onHoldSince` (from the `Clock`).
- `EscalationPolicy.shouldEscalateForResolution` gets the paused time as well. The On Hold status stays excluded (SR-21 allow list): while On Hold the adjusted deadline moves forward anyway, so the two rules agree.
- Names as in the class diagram v1.1 (HD-109): `onHoldSince`, `totalOnHold` – the same names in code, UML and migration V5.
- F-b (`hold()` / `resume()`) is Sinem's card before the session (22–23 Dec).
- The 2-argument `isResponseOverdue` is removed in its own REFACTOR commit before the first CR-2 Red, so TDD #9 shows only CR-2 changes.

## 5. Effect on existing tests (the list the plan asks for)

| Test(s) | Effect | Why |
|---|---|---|
| `DeadlineCalculatorTest` – 4 resolution values (HD-107) | **Unchanged** | They use the existing method = no pause |
| `DeadlineCalculatorTest` – 7 response tests with values or `firstRespondedAt` (HD-56, HD-79, HD-91, HD-106) | **Unchanged** | First response cannot be paused (F-a) |
| `DeadlineCalculatorTest` – `highPriorityTicketIsOverdueOneSecondAfterResponseDeadline`, `highPriorityTicketIsNotOverdueExactlyAtResponseDeadline` (HD-56) | **Changed** (to the 3-argument `isResponseOverdue` with `firstRespondedAt = null`) | The 2-argument `isResponseOverdue(priority, createdAt)` is used only by these two tests; since HD-106 every caller passes `firstRespondedAt`. Proposal: remove the 2-argument method and keep the two boundary checks on the 3-argument one |
| `EscalationPolicyTest` – 6 resolution tests (HD-115) | **Changed call, same expectation** | `shouldEscalateForResolution` gets the paused time (`Duration.ZERO` in these tests). `highTicketOnHoldIsNotEscalatedAfterResolutionDeadline` stays valid: On Hold is not escalatable (SR-21), and after CR-2 its deadline also moves |
| `EscalationPolicyTest` – 8 first-response tests (HD-112, HD-115 guards) | **Unchanged** | F-a |
| Tests removed | **None** – only the 2-argument method above (its two tests are moved, not dropped) | |

**Not affected:** auto-close (HD-116, T10) and the reopen window (SR-10) count from `resolvedAt`, not from the deadlines, so On Hold does not move them.

New tests (TDD #9): one hold adds its duration to the resolution deadline; two holds add up; a ticket that is On Hold now counts the time up to now; exactly at the adjusted deadline → not overdue (E9); reopen restarts the pause (F-d); a High ticket that would have missed the original deadline but not the adjusted one is not escalated (O3).

## 6. Affected requirements and documents

- SRS 1.1.7: A5 → superseded by CR-2; SR-15 gets one sentence that the first-response deadline cannot pause in practice (F-a); SR-11 mentions the pause; SR-14 / SR-25 unchanged.
- `docs/traceability.md`: SR-11, SR-15 and SR-21 rows (Sinem, after the session).
- `docs/change-log.md`: CR-2 status → implemented after the pair session.
- UML: state diagram (On Hold note), class diagram (`onHoldSince`, `totalOnHold`).
- `docs/specifications.md`: scenario 3, AC3.6 note ("after CR-2 the resolution deadline itself pauses") becomes the rule.

## 7. Effort and risk

- Effort: `hold()` / `resume()` (F-b) ≈ half a day; the pause itself ≈ half a day in the pair session.
- Risk: medium – touches the deadline code that escalation and the dashboard use. Mitigation: the existing tests above stay as a safety net; the only changed tests are listed in section 5.
