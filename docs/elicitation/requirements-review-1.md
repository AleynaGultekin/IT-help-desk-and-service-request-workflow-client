# Requirements Review 1 – Findings and Decisions

| | |
| --- | --- |
| Date | 10 December 2026 |
| Reviewed | `docs/SRS.md` v0.2 – user requirements UR-1 – UR-6, system requirements SR-1 – SR-12, assumptions A1 – A6, open questions 1 – 9 |
| Client (simulated) | Sümeyye Nur Genç as IT Unit Manager |
| Team | Sinem Tanrıver (requirements owner) |
| Raw answers | `review-1-answers-raw.md` (R1 – R7 below = answer number) |
| Result | `docs/SRS.md` v0.3 |

> Simulated review: the client is a role-player, not a real IT unit.

## 1. Findings by validation criterion

| # | Criterion | Finding | Source | Decision | Change |
| --- | --- | --- | --- | --- | --- |
| F1 | Validity | Two different deadline tables existed: the project plan (High 4 h / 24 h, Critical 1 h / 8 h) and our document analysis proposal (High 2 h, Critical 30 min). UR-6 pointed to the second. | R1 | Client chose the plan values, in calendar hours. The document analysis table is superseded. | New SR-15; UR-6 status; A4 confirmed; note in `document-analysis.md` section 4 |
| F2 | Completeness | No rule for deadlines while a ticket has no priority yet (status New), or after the priority changes (open question 8). | R2, R7 | Medium is the default until the manager sets a priority. On a priority change both deadlines are recalculated from the creation time. | New SR-14; glossary "Deadline" |
| F3 | Verifiability | "First response" was an assumption (open question 9), so SR-11 could not be tested for the first-response deadline. | R3 | First response = the moment the manager assigns a technician. | Glossary "First response"; open question 9 closed |
| F4 | Realism | The reopen rule (2 reopens within 7 days) was our assumption; the client was unsure in interview 1 (Q23, Q24). | R4 | Client accepts 2 reopens within 7 days. | UR-5 status; A3 confirmed |
| F5 | Consistency | The transition table assumes the manager cannot reopen (T12, MG = ❌). The client says a manager's reopen counts toward the limit, so the manager can reopen. | R4 | The manager can reopen; requester and manager reopens share the limit of 2. The 7-day window is assumed to apply to the manager too (to confirm). | UR-5 statement; SR-9; transition table T12 to be updated by Aleyna |
| F6 | Completeness | No requirement to keep a record of reopens. | R4 | Every reopen is recorded in the ticket history. | New SR-13 |
| F7 | Realism | Cancel only while New (A1) was an assumption (interview 1, Q9 was unclear). | R5 | Confirmed. After assignment the requester asks the manager. Team proposal: the manager uses force close (T11) with a reason – to confirm. | A1 confirmed; new open question |
| F8 | Consistency | UR-6 and SR-12 let Technicians see all open and overdue tickets; the client wants Technicians to see only their assigned tickets. | R6 | Manager sees all tickets; a Technician sees only tickets assigned to them. "Overall workload" for the manager is a new requirement candidate. | UR-6 statement; SR-12 |
| F9 | Comprehensibility | The client could not tell what exactly a Technician sees on the dashboard. | R6, R7 | Partly answered (own tickets only); details stay open. | New open question |
| F10 | Completeness | The effect of On Hold on deadlines is not defined. A5 assumes deadlines do not pause in v1. | R7 | Stays open; A5 stays an assumption. Likely change request (plan CR-2). | Open question kept |
| F11 | Completeness | No rule on whether cancelling or reopening needs a reason. | R7 | Open; asked back to the client. | New open questions |
| F12 | Comprehensibility | The client asked what happens when a priority changes. | R7 | Answered by F2 (SR-14). The manager is the only role that can change it (SR-5) and the change is recorded (SR-6). | – |
| F13 | Traceability | Every change above is linked to its answer (R1 – R7), and every new system requirement refines an existing user requirement (SR-13 → UR-5, SR-14 and SR-15 → UR-6). | – | No orphan requirements. A full traceability matrix is still to come (SRS section 10). | – |

## 2. Requirements confirmed without change

UR-1, UR-2, UR-3, UR-4 and SR-1 – SR-8, SR-10, SR-11: the client had no remarks ("Overall, the requirements look fine to me", R7).

## 3. Still open after this review

1. Should the deadline clock pause while a ticket is On Hold? (F10)
2. Minimum length of the resolution note (open question 7 – not asked in this review).
3. Should cancelling a ticket require a reason? (F11)
4. Should reopening a ticket require a reason? (F11)
5. What exactly does a Technician see on the dashboard? (F9)
6. After assignment, is a cancellation request handled by the manager's force close (T11) with a reason? (F7)
7. Does the 7-day window also limit the manager's reopen? (F5)

## 4. Follow-up

- Aleyna: update T12 in `docs/transition-permissions-draft.md` (MG may reopen; shared limit).
- Esra: `DeadlineCalculator` values already match SR-15; Medium default and recalculation (SR-14) are new test cases.
- Sinem: send the open questions above to the client; add the remaining SRS v1.0 parts (section 10).
