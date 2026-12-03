# Ticket Transition Permissions – Decision Table (DRAFT v0.2)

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

✅ = allowed · ❌ = 403, status unchanged · ❓ = open question (current assumption in brackets)

| # | Current → Target | RQ-own | RQ-other | TE-asg | TE-other | MG | SYS | Extra conditions | Source |
|---|---|---|---|---|---|---|---|---|---|
| T1 | New → Assigned | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | Assignee must be a technician | P1, Q13, Q14 |
| T2 | New → Cancelled | ✅ | ❌ | ❌ | ❌ | ❓ (❌) | ❌ | Only while New | P1, Q9 |
| T3 | Assigned → Assigned (reassign) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | Optimistic locking on concurrent assign | P1, Q16 |
| T4 | Assigned → In Progress | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | | P1, Q18 |
| T5 | In Progress → On Hold | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | Waiting for requester info or a part | P1, Q21 |
| T6 | On Hold → In Progress | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | | P1 |
| T7 | In Progress → Resolved | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | Resolution note ≥ 20 chars + resolution category | P1, P2, Q19 |
| T8 | On Hold → Resolved | ❌ | ❌ | ❓ (❌) | ❌ | ❌ | ❌ | Assumption: back to In Progress first | – |
| T9 | Resolved → Closed (confirm) | ✅ | ❌ | ❌ | ❌ | – | ❌ | | P1, Q18 |
| T10 | Resolved → Closed (auto) | – | – | – | – | – | ✅ | 7 days in Resolved with no action | P4, Q20 |
| T11 | Any non-terminal → Closed (force close) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❓ reason required? (yes) | P1, Q18 |
| T12 | Resolved → Assigned (reopen) | ✅ | ❌ | ❌ | ❌ | ❓ (❌) | ❌ | Reopen count < 2 **and** within 7 days of Resolved | P3, Q22–Q25 |
| T13 | Closed / Cancelled → any | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | Terminal; open a new ticket | P3, Q26 |
| T14 | Change priority (no state change) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | Not a transition, same 403 rule | Q10, Q12 |

Every ❌ cell: response **403** and the status does **not** change (NFR-2: one parameterised test over all cells).

## What the interview changed or confirmed

| Topic | Client said | Effect on this table |
|---|---|---|
| Who changes statuses (Q18) | Technicians update their own tickets, manager can change when necessary, users confirm the fix | Confirms TE-asg / MG / RQ-own columns |
| Cancel (Q9) | Users may cancel, but "if a technician has already started working on it, we should probably check first" | **Conflict:** P1 allows cancel only while New. Client may accept cancel while Assigned (work not started). Open question 1 |
| Priority (Q10, Q12) | Users can say how urgent it is, manager decides; priority can change later | Confirms T14 (manager only). Requester "urgency hint" is a new requirement candidate |
| Reopen limit and window (Q23, Q24) | No strict number, unsure about the period | **Conflict:** P3 (2 reopens / 7 days) is still our assumption. Keep it, but mark it as "to confirm" in the SRS |
| Manager reopen (Q25) | "Depends on why the manager is reopening it" | Still open – open question 3 |
| Auto-close (Q20) | Give users "some time", unsure how long | P4 (7 days) stays an assumption |
| Cannot reopen (Q26) | User opens a new ticket, but the previous history must be visible | New requirement candidate: link new ticket to the old one |

## Open questions for the client (role-player)

1. Can a requester cancel an **Assigned** ticket before work starts (Q9)? (assumed: no, only New)
2. Can a technician resolve directly from On Hold? (assumed: no)
3. Can a manager reopen, and does it count toward the 2-reopen limit (Q25)? (assumed: manager cannot reopen)
4. Does force close need a reason text? (assumed: yes)
5. Does reassignment of an In Progress ticket reset it to Assigned? (assumed: yes)
6. Is "2 reopens within 7 days" acceptable as a first rule, to be reviewed after use (Q23, Q24)?

## Candidate TDD cycles from this table

- **#1 (Aleyna):** T7 with TE-other → 403, status stays In Progress.
- **#2 (Aleyna):** T7 with a 19-character note → rejected; 20 characters → accepted (boundary).
- Later: `@ParameterizedTest` over every row × actor (NFR-2).
