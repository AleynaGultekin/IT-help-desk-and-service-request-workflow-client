# Requirements Review 2 – Findings and Decisions

| | |
| --- | --- |
| Date | 10 December 2026 |
| Reviewed | The 7 open questions after review 1 (`requirements-review-1.md`, section 3) |
| Client (simulated) | Sümeyye Nur Genç as IT Unit Manager |
| Team | Sinem Tanrıver (requirements owner) |
| Raw answers | `review-2-answers-raw.md` (R1 – R7 below = answer number) |
| Result | `docs/SRS.md` v0.4 |

> Simulated review: the client is a role-player, not a real IT unit.

## 1. Findings by validation criterion

| # | Criterion | Finding | Source | Decision | Change |
| --- | --- | --- | --- | --- | --- |
| G1 | Validity | The client wants the deadline clock to pause while a ticket is On Hold. This contradicts A5 (no pause in v1) and changes the deadline rule already implemented in `DeadlineCalculator`. | R1 | Accepted as a **change request** after the v1.0 baseline, not as a v1 requirement: it matches the planned change CR-2 (project plan, week 4). A5 stays for v1. | A5 note; open question removed |
| G2 | Realism | The 20-character minimum for the resolution note (A6, P2) was our assumption. | R2 | Confirmed. | A6 confirmed; new UR-7 and SR-16 |
| G3 | Completeness | No requirement described resolving a ticket (note and category); SR-8 already referred to a "minimum length". | R2 | Resolution requires a note of at least 20 characters and a category. | New UR-7, SR-16 |
| G4 | Completeness | No rule for cancelling a ticket, and no reason was required. | R3 | Requester cancels only while New and must give a reason. | New UR-8, SR-17 |
| G5 | Completeness | Reopen did not require a reason. | R4 | Requester and manager must give a reason; it is stored with the reopen record. | UR-5 statement; SR-13 |
| G6 | Comprehensibility | What a Technician sees on the dashboard was unclear (review 1, F9). | R5 | Own open and overdue tickets, with counts and deadlines. | SR-12 |
| G7 | Completeness | Cancelling after assignment had no defined path (review 1, F7). | R6 | The manager force-closes the ticket with a reason; the action is recorded in the history. | New UR-8, SR-18 |
| G8 | Consistency | Whether the 7-day window also limits the manager was open (review 1, F5). | R7 | Same 7-day window for everyone. SR-10 already applies to every reopen, so no change was needed. | UR-5 status |
| G9 | Traceability | New SR-16 – SR-18 trace to new UR-7 and UR-8; every change links to R1 – R7. | – | No orphan requirements. | – |

## 2. Still open

None from the client for v1. G1 (pause on On Hold) goes to the change log as CR-2 once SRS v1.0 is baselined.

## 3. Follow-up

- Aleyna: transition table – T2 (cancel) and T11 (force close) need a reason; T12 reopen needs a reason; T12 MG ✅ with the same 7-day window.
- Esra: CR-2 (pause on On Hold) will change `DeadlineCalculator` in week 4; no change now.
- Sinem: baseline SRS v1.0 after section 10 items; open CR-2 in the change log.
