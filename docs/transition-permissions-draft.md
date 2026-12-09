# Ticket Transition Permissions – Decision Table (DRAFT v0.4)

> Owner: Aleyna Gültekin. Status: **draft for Week 2** – assumptions still to be confirmed with the client (role-player).
> Sources: project plan "Initial rules" 1–4 (P1–P4) and Elicitation 1 interview answers (`docs/elicitation/interview-1-answers-raw.md`, Q = question number).
> Used for: TDD cycle #1 and #2 (Aleyna), parameterised permission test for NFR-2.

## States (7)

`New` · `Assigned` · `In Progress` · `On Hold` · `Resolved` · `Closed` · `Cancelled`
Terminal states: `Closed`, `Cancelled`.
The client listed New, Assigned, In Progress, Resolved, Closed and "something like On Hold" (Q17); Cancelled follows from Q9.

## Actors

| Code | Actor | Condition |
|---|---|---|
| RQ-own | Requester | owner of the ticket |
| RQ-other | Requester | not the owner |
| TE-asg | Technician | assignee of the ticket |
| TE-other | Technician | not the assignee |
| MG | IT Unit Manager | – |
| SYS | System (scheduler, Clock) | – |

## Decision table

✅ = allowed · ❌ = **403**, status unchanged (wrong role or not the owner/assignee) · ⛔ = **409**, status unchanged (transition not valid from the current status) · ❓ = open question (current assumption in brackets). Every cell is ✅, ❌, ⛔ or ❓ – no empty cells, so the table can drive a parameterised test. Response codes follow SR-8 in `docs/SRS.md`.

| # | Current → Target | RQ-own | RQ-other | TE-asg | TE-other | MG | SYS | Extra conditions | Source |
|---|---|---|---|---|---|---|---|---|---|
| T1 | New → Assigned | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | Assignee must be a technician | P1, Q13, Q14 |
| T2 | New → Cancelled | ✅ | ❌ | ❌ | ❌ | ❓ (❌) | ❌ | Only while New | P1, Q9 |
| T3 | Assigned → Assigned (reassign) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | Optimistic locking on concurrent assign | P1, Q16 |
| T15 | In Progress → Assigned (reassign) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❓ status resets to Assigned for the new technician (yes) | Q16, open question 5 |
| T16 | On Hold → Assigned (reassign) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❓ status resets to Assigned for the new technician (yes) | Q16, open question 5 |
| T4 | Assigned → In Progress | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | | P1, Q18 |
| T5 | In Progress → On Hold | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | Waiting for requester info or a part | P1, Q21 |
| T6 | On Hold → In Progress | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | | P1 |
| T7 | In Progress → Resolved | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | Resolution note + resolution category; ❓ note ≥ 20 chars (assumption) | P1, P2 (20 chars), Q19 (note required, no minimum length decided) |
| T8 | On Hold → Resolved | ❌ | ❌ | ❓ (⛔) | ❌ | ❌ | ❌ | Assumption: back to In Progress first, so for TE-asg this is a status problem (409), not a role problem | Team assumption, open question 2 |
| T9 | Resolved → Closed (confirm) | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | Manager closes via T11 instead | P1, Q18 |
| T10 | Resolved → Closed (auto) | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | When now > resolvedAt + 7 days (see time boundaries) | P4, Q20 |
| T11 | Any non-terminal → Closed (force close) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❓ reason required? (yes) | P1, Q18 |
| T12 | Resolved → Assigned (reopen) | ✅ | ❌ | ❌ | ❌ | ❓ (❌) | ❌ | Reopen count < 2 **and** now ≤ resolvedAt + 7 days (see time boundaries) | P3, Q22–Q25 |
| T13 | Closed / Cancelled → any | ⛔ | ❌ | ⛔ | ❌ | ⛔ | ⛔ | Terminal; open a new ticket. RQ-other / TE-other get 403 because they may not act on this ticket at all (403 is checked first) | P3, Q26, SR-8 |
| T14 | Change priority (no state change) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | Not a transition, same 403 rule | Q10, Q12 |

Every ❌ cell: response **403**; every ⛔ cell: response **409**. In both cases the status does **not** change (NFR-2: one parameterised test over all cells).

## 403 or 409? (SR-8)

| Situation | Code | Example |
|---|---|---|
| Actor has the wrong role, or is not the owner/assignee | 403 | TE-other tries T7 (In Progress → Resolved) |
| Transition is not defined from the current status | 409 | The owner, the assignee or the manager tries Closed → Assigned (T13); a pair that is not a row in this table, e.g. New → Resolved |

Order of checks (team assumption, to confirm in review): **403 first, then 409**. If an actor may never perform the transition, they get 403 whatever the current status is, so the response does not reveal the ticket's status to someone who should not see it.

Not covered yet: the code for a business-rule failure on an otherwise valid transition (note shorter than 20 characters on T7, reopen limit or 7-day window on T12). To be agreed with Sinem in SR-8 before TDD #2.

## Time boundaries (Resolved + 7 days)

Same convention as the deadline rule (plan rule 5: exactly at the deadline is not overdue, 1 second later is):

| Situation | Rule | Example (resolvedAt = 1 Dec 10:00:00) |
|---|---|---|
| Reopen (T12) | allowed while `now ≤ resolvedAt + 7 days` | 8 Dec 10:00:00 → allowed; 8 Dec 10:00:01 → rejected |
| Auto-close (T10) | happens when `now > resolvedAt + 7 days` | at 8 Dec 10:00:01 or later the scheduler closes it |

So the two rules never overlap: at the exact 7-day moment the ticket can still be reopened; one second later it can only be auto-closed. This matches planned TDD cycle #4 (Sinem). All times come from the injected `Clock`.

## What the interview changed or confirmed

| Topic | Client said | Effect on this table |
|---|---|---|
| Who changes statuses (Q18) | Technicians update their own tickets, manager can change when necessary, users confirm the fix | Confirms TE-asg / MG / RQ-own columns |
| Cancel (Q9) | Users may cancel, but "if a technician has already started working on it, we should probably check first" | **Conflict:** P1 allows cancel only while New. Client may accept cancel while Assigned (work not started). Open question 1 |
| Priority (Q10, Q12) | Users can say how urgent it is, manager decides; priority can change later | Confirms T14 (manager only). Requester "urgency hint" is a new requirement candidate |
| Reopen limit and window (Q23, Q24) | No strict number, unsure about the period | **Conflict:** P3 (2 reopens / 7 days) is still our assumption. Keep it, but mark it as "to confirm" in the SRS |
| Manager reopen (Q25) | "Depends on why the manager is reopening it" | Still open – open question 3 |
| Auto-close (Q20) | Give users "some time", unsure how long | P4 (7 days) stays an assumption |
| Resolution note (Q19) | Technicians should write what the problem was and how they fixed it; no minimum length decided | Note is required; the 20-character minimum (P2) is our assumption – open question 7 |
| Cannot reopen (Q26) | User opens a new ticket, but the previous history must be visible | New requirement candidate: link new ticket to the old one |

## Open questions for the client (role-player)

1. Can a requester cancel an **Assigned** ticket before work starts (Q9)? (assumed: no, only New)
2. Can a technician resolve directly from On Hold? (assumed: no)
3. Can a manager reopen, and does it count toward the 2-reopen limit (Q25)? (assumed: manager cannot reopen)
4. Does force close need a reason text? (assumed: yes)
5. Does reassignment of an In Progress ticket reset it to Assigned? (assumed: yes)
6. Is "2 reopens within 7 days" acceptable as a first rule, to be reviewed after use (Q23, Q24)?
7. Should the resolution note have a minimum length, e.g. 20 characters (Q19)? (assumed: yes, 20)

## Candidate TDD cycles from this table

- **#1 (Aleyna):** T7 with TE-other → 403, status stays In Progress.
- **#2 (Aleyna):** T7 with a 19-character note → rejected; 20 characters → accepted (boundary). The 20-character limit is an assumption (open question 7); if the client changes it, only the constant and this test change.
- Later: `@ParameterizedTest` over every row × actor (NFR-2).