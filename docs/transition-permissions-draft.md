# Ticket Transition Permissions – Decision Table (DRAFT v0.6)

> Owner: Aleyna Gültekin. Status: **draft for Week 2** – updated after requirements reviews 1 and 2 with the client (role-player); two team assumptions remain (open questions 2 and 5).
> Sources: project plan "Initial rules" 1–4 (P1–P4); Elicitation 1 interview answers (`docs/elicitation/interview-1-answers-raw.md`, Q = question number); requirements review 1 (`docs/elicitation/requirements-review-1.md`, findings F1–F13, answers R1–R7 in `review-1-answers-raw.md`); requirements review 2 (`docs/elicitation/requirements-review-2.md`, findings G1–G9, answers R1–R7 in `review-2-answers-raw.md`).
> Used for: TDD cycle #1 and #2 (Aleyna), parameterised permission test for NFR-2 and SR-8.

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
| T2 | New → Cancelled | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | Only while New; reason required (SR-17). The manager does not cancel; after assignment the requester asks the manager, who uses T11 | P1, Q9, Review 1 F7, Review 2 G4, G7 |
| T3 | Assigned → Assigned (reassign) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | Optimistic locking on concurrent assign | P1, Q16 |
| T15 | In Progress → Assigned (reassign) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❓ status resets to Assigned for the new technician (yes) | Q16, open question 5 |
| T16 | On Hold → Assigned (reassign) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❓ status resets to Assigned for the new technician (yes) | Q16, open question 5 |
| T4 | Assigned → In Progress | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | Only the assignee (SR-19) | P1, Q18, SR-19 |
| T5 | In Progress → On Hold | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | Only the assignee (SR-19); waiting for requester info or a part | P1, Q21, SR-19 |
| T6 | On Hold → In Progress | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | Only the assignee (SR-19) | P1, SR-19 |
| T7 | In Progress → Resolved | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | Only the assignee (SR-19); resolution note of at least 20 characters + resolution category (SR-16) | P1, P2, Q19, Review 2 G2, G3, SR-19 |
| T8 | On Hold → Resolved | ❌ | ❌ | ❓ (⛔) | ❌ | ❌ | ❌ | Assumption: back to In Progress first, so for TE-asg this is a status problem (409), not a role problem | Team assumption, open question 2 |
| T9 | Resolved → Closed (confirm) | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | Manager closes via T11 instead | P1, Q18 |
| T10 | Resolved → Closed (auto) | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | When now > resolvedAt + 7 days (see time boundaries) | P4, Q20 |
| T11 | Any non-terminal → Closed (force close) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | Reason required; recorded in the history (SR-18). Also the path for a cancellation request after assignment | P1, Q18, Review 2 G7 |
| T12 | Resolved → Assigned (reopen) | ✅ | ❌ | ❌ | ❌ | ✅ | ❌ | Reopen count < 2, shared by requester and manager (SR-9) **and** now ≤ resolvedAt + 7 days for everyone (SR-10, see time boundaries); reason required, stored with the reopen record (SR-13) | P3, Q22–Q25, Review 1 R4, F4, F5, Review 2 G5, G8 |
| T13 | Closed / Cancelled → any | ⛔/❌ | ❌ | ⛔/❌ | ❌ | ⛔/❌ | ⛔/❌ | Terminal; open a new ticket. ⛔/❌ = depends on the target status, see "403 or 409?" (e.g. RQ-own: Closed → Assigned = 409, Closed → In Progress = 403) | P3, Q26, SR-8 |
| T14 | Change priority (no state change) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | Not a transition, same 403 rule | Q10, Q12 |

Every ❌ cell: response **403**; every ⛔ cell: response **409**. In both cases the status does **not** change (NFR-2 for the 403 cells and SR-8 for the 409 cells: one parameterised test over all cells).

## 403 or 409? (SR-8)

| Situation | Code | Example |
|---|---|---|
| Actor has the wrong role, or is not the owner/assignee | 403 | TE-other tries T7 (In Progress → Resolved) – SR-19 |
| Actor may reach the target status in some row, but not from the current status | 409 | TE-asg tries Assigned → Resolved (must start work first); RQ-own tries Closed → Assigned (T13) |

Rule (agreed in the HD-62 review):
1. Does the actor have **any** ✅ row in this table with the same **target** status? If not → **403**. The actor may never reach that status, whatever the current status is, so the response does not reveal the ticket's status.
2. If yes, but the current status is not valid for that row → **409**.

A ❓ cell counts as the assumption in brackets (e.g. T8 TE-asg = ⛔) until the client answers. Remaining ❓ cells: T8, T15, T16.

Examples for T13 (Closed): RQ-own → In Progress = 403 (a requester never starts work); RQ-own → Assigned = 409 (reopen exists in T12, but not from Closed); TE-asg → Assigned = 403 (only the manager assigns).

## Business-rule failures on a valid transition

Actor and transition are allowed, but the request or the ticket's history breaks a rule. The status stays unchanged.

| Situation | Code | Reason | SRS |
|---|---|---|---|
| Resolution note shorter than 20 characters, or no category (T7) | 400 | Input validation, same as SR-2 | SR-8, SR-16 |
| Missing reason for cancel (T2), force close (T11) or reopen (T12) | 400 | Input validation – confirmed by Sinem in the HD-71 review | SR-8, SR-13, SR-17, SR-18 |
| Reopen limit reached (T12) | 409 | The ticket's history does not allow it | SR-9 |
| Reopen after the 7-day window (T12) | 409 | The ticket's state does not allow it | SR-10 |

## Time boundaries (Resolved + 7 days)

Same convention as the deadline rule (plan rule 5: exactly at the deadline is not overdue, 1 second later is):

| Situation | Rule | Example (resolvedAt = 1 Dec 10:00:00) |
|---|---|---|
| Reopen (T12) | allowed while `now ≤ resolvedAt + 7 days`, where `resolvedAt` is the **latest** resolution (after a reopen and a new resolution the window starts again) | 8 Dec 10:00:00 → allowed; 8 Dec 10:00:01 → rejected |
| Auto-close (T10) | happens when `now > resolvedAt + 7 days` | at 8 Dec 10:00:01 or later the scheduler closes it |

So the two rules never overlap: at the exact 7-day moment the ticket can still be reopened; one second later it can only be auto-closed. This matches planned TDD cycle #4 (Sinem). All times come from the injected `Clock`.

## What the interview changed or confirmed

| Topic | Client said | Effect on this table |
|---|---|---|
| Who changes statuses (Q18) | Technicians update their own tickets, manager can change when necessary, users confirm the fix | Confirms TE-asg / MG / RQ-own columns |
| Cancel (Q9) | Users may cancel, but "if a technician has already started working on it, we should probably check first" | **Conflict:** P1 allows cancel only while New. Client may accept cancel while Assigned (work not started). Open question 1 – answered in the reviews, see below |
| Priority (Q10, Q12) | Users can say how urgent it is, manager decides; priority can change later | Confirms T14 (manager only). Requester "urgency hint" is a new requirement candidate |
| Reopen limit and window (Q23, Q24) | No strict number, unsure about the period | **Conflict:** P3 (2 reopens / 7 days) is still our assumption. Keep it, but mark it as "to confirm" in the SRS – confirmed in review 1, see below |
| Manager reopen (Q25) | "Depends on why the manager is reopening it" | Open question 3 – answered in review 1, see below |
| Auto-close (Q20) | Give users "some time", unsure how long | P4 (7 days) stays an assumption |
| Resolution note (Q19) | Technicians should write what the problem was and how they fixed it; no minimum length decided | Note is required; the 20-character minimum (P2) is our assumption – open question 7 – confirmed in review 2, see below |
| Cannot reopen (Q26) | User opens a new ticket, but the previous history must be visible | New requirement candidate: link new ticket to the old one |

## What requirements reviews 1 and 2 changed or confirmed

| Topic | Client said (source) | Effect on this table |
|---|---|---|
| Reopen limit (review 1, R4 / F4) | Two reopens within seven days is reasonable | P3 confirmed (open question 6) |
| Manager reopen (review 1, R4 / F5) | "A manager's reopen should count too" | T12 MG ✅; shared limit of 2 (open question 3) |
| Cancel after assignment (review 1, R5 / F7; review 2, R6 / G7) | Requester cancels only while New; afterwards the manager force-closes with a reason | T2: requester only, MG ❌; T11 is the path after assignment (open question 1) |
| Resolution note (review 2, R2 / G2, G3) | 20-character minimum confirmed; a category is required | T7 conditions confirmed (open question 7) |
| Reasons (review 2, G4, G5, G7) | Cancel, reopen and force close need a reason | Reason added to T2, T11, T12 (open question 4) |
| 7-day window for the manager (review 2, R7 / G8) | Same window for everyone | T12 condition applies to MG too |

## Open questions – status after requirements reviews 1 and 2

1. Can a requester cancel an **Assigned** ticket before work starts (Q9)? → **Answered: no.** Only while New; after assignment the manager force-closes (review 1 F7, review 2 G7).
2. Can a technician resolve directly from On Hold? → **Still open** (not asked yet; Sinem adds it to the next client review). Team assumption: no – back to In Progress first.
3. Can a manager reopen, and does it count toward the 2-reopen limit (Q25)? → **Answered: yes, and yes** – shared limit of 2 (review 1 F5), same 7-day window (review 2 G8).
4. Does force close need a reason text? → **Answered: yes** (review 2 G7, SR-18).
5. Does reassignment of an In Progress ticket reset it to Assigned? → **Still open** (not asked yet; Sinem adds it to the next client review). Team assumption: yes.
6. Is "2 reopens within 7 days" acceptable as a first rule (Q23, Q24)? → **Answered: yes** (review 1 F4).
7. Should the resolution note have a minimum length, e.g. 20 characters (Q19)? → **Answered: yes, 20** (review 2 G2, SR-16).

## Candidate TDD cycles from this table

- **#1 (Aleyna):** T7 with TE-other → 403, status stays In Progress.
- **#2 (Aleyna):** T7 with a 19-character note → rejected (400); 20 characters → accepted (boundary). The 20-character limit is confirmed by the client (review 2 G2, SR-16).
- Later: `@ParameterizedTest` over every row × actor (NFR-2, SR-8).