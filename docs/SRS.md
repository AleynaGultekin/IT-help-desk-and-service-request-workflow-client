# Software Requirements Specification – IT Help Desk

**Group 9 – Topic 4: IT Help Desk and Service Request Workflow**\
**Version:** 1.2.1 – release v1.0 (baseline 1.0 + CR-1, CR-2, CR-4, CR-6; 1.2.1: status fields only)\
**Owner:** Sinem Tanrıver (requirements); sections 2–3 to be reviewed by the whole team\
**Status:** Reviewed with the client role-player on 10 Dec 2026 (`docs/elicitation/requirements-review-1.md`, `docs/elicitation/requirements-review-2.md`). Baselined as v1.0 on 10 Dec 2026. From now on every change goes through the change log (`docs/change-log.md`).

---

## 1. Introduction

### 1.1 Purpose

This document describes what the IT Help Desk system must do and the rules it must follow. It is written for the team, the instructor and the client role-player. It will be updated through the project; every change is recorded in the change history (section 11).

### 1.2 Product overview

Students and staff of a university ask the IT unit for help by e-mail, phone or walk-in. Requests get lost, nobody knows who is responsible, and some take too long (interview 1, Q1–Q5). The system gives every request a ticket with an owner, a status and deadlines, and gives the IT Unit Manager one view of open and overdue work.

### 1.3 Sources

| Source | File |
| --- | --- |
| Interview 1 (simulated client) | `docs/elicitation/interview-1-notes.md`, `docs/elicitation/interview-1-answers-raw.md` |
| Document analysis of university IT service levels | `docs/elicitation/document-analysis.md` |
| Requirements review 1 (simulated client) | `docs/elicitation/requirements-review-1.md`, `docs/elicitation/review-1-answers-raw.md` |
| Requirements review 2 (simulated client) | `docs/elicitation/requirements-review-2.md`, `docs/elicitation/review-2-answers-raw.md` |
| Project proposal | `docs/proposal.md` |
| Transition permission table (draft) | `docs/transition-permissions-draft.md` |

## 2. Scope

### 2.1 In scope (MVP)

| # | Capability | Used by | Priority |
| --- | --- | --- | --- |
| C1 | Create a ticket (title, description, category, contact information) | Requester | Must |
| C2 | Classify and prioritise (Low / Medium / High / Critical) | Manager | Must |
| C3 | Assign and reassign a technician | Manager | Must |
| C4 | Role-based status changes, including a reopening limit | All roles | Must |
| C5 | First-response and resolution deadlines, overdue detection | System | Must |
| C6 | Dashboard of open and overdue tickets | Manager, Technician | Should |

### 2.2 System boundary

- **Inside:** tickets, users with roles (Requester, Technician, Manager), status changes, deadlines, the dashboard. The ticket history records priority changes (SR-6), reopens (SR-13), resolve, On Hold and resume, the reassignment from On Hold, escalations and the removal of the escalation flag (SR-22, SR-24) and auto-close (SR-26); starting work and ordinary assignment are not recorded in v1.0 (D32).
- **Outside:** e-mail, campus login (SSO), the equipment being repaired. Users are seeded test accounts; all data is synthetic. Time is read from an injected `Clock`.

### 2.3 Out of scope

| Item | Reason |
| --- | --- |
| External e-mail integration (creating tickets from e-mail, notifications) | Deferred in the proposal; not needed for the core workflow |
| Automatic machine diagnosis | Deferred in the proposal |
| Report export (PDF / Excel) | Deferred in the proposal; the dashboard covers the client's first need |
| List of all tickets for a requester (UR-2), NFR-6 | Removed from v1.0 (CR-4); the client confirmed on 24 Dec 2026 that reading by id and the dashboard are enough for now |
| Cancel by the requester (SR-17, T2) and force close by the manager (SR-18, T11) | Deferred after v1.0 (CR-6, 24 Dec 2026 scope freeze) |
| Requester confirms the resolution (T9) | Cut for v1.0 (D29): a resolved ticket is closed by the 7-day auto-close (SR-26) |
| Reassignment suggestion on the dashboard (part of SR-23) | Known limitation of v1.0 (D30) |
| History entries for starting work and for ordinary assignment | Known limitation of v1.0 (D32 narrowed, 24 Dec 2026): no SR asks for them |
| Working-hours calendar for deadlines | v1 uses calendar hours (decision D-6); see document analysis DR-8 |
| Real campus login (SSO) | Users are simulated with Spring Security and seeded accounts |

## 3. Stakeholders

| Stakeholder | Goal | Possible conflict | Decision authority | Communication |
| --- | --- | --- | --- | --- |
| Requester (student / staff) | Get the problem solved quickly and follow its status | Wants every request treated as urgent; wants to reopen without limits | Suggests urgency; reopens own ticket (confirming is cut for v1.0, D29) | Through the system |
| IT Technician | Clear assignments and enough information to work | Does not want to be overloaded; wants to pause the clock while waiting | Updates status of assigned tickets | Through the system |
| IT Unit Manager (client) | Control workload, meet deadlines, see delays | Requester urgency vs team capacity | Sets priority, assigns; force close deferred after v1.0 (CR-6); final say on rules | Weekly client meeting (role-player) |
| Department secretaries, lecturers, university administration (affected, not users) | IT problems in their units fixed without delay; administration interested in reports | Not represented in the system | None in the system | Through the IT Unit Manager |
| Development team (Group 9) | Deliver a tested MVP in six weeks | Scope growth vs time | Proposes rules and assumptions | Team meeting, Jira, pull requests |
| Instructor | Approves scope and feasibility | – | Approves scope | Checkpoints, e-mail |

## 4. Glossary

| Term | Meaning |
| --- | --- |
| Ticket | One request for IT help, with a status, priority, owner and history |
| Requester | The student or staff member who opened the ticket |
| Assignee | The technician currently responsible for the ticket |
| Priority | Low, Medium, High or Critical; set by the manager |
| First response | The moment the manager assigns a technician to the ticket (confirmed in review 1, F3) |
| Resolution | The moment the technician sets the ticket to Resolved |
| Deadline | The latest time for first response or resolution, calculated in calendar hours from the creation time and the priority (SR-15). Medium applies until a priority is set; a priority change recalculates both deadlines from the creation time (SR-14). |
| Overdue | A ticket whose current time is later than a deadline that has not been met. Exactly at the deadline is not overdue. |
| On Hold | Work is paused, e.g. waiting for the requester or a part |
| Reopen | The requester or the manager moves a Resolved ticket back to Assigned because the problem is not solved |
| Auto-close | The system closes a Resolved ticket when no one acts on it within 7 days |
| Force close | The manager closes a non-terminal ticket directly |
| Terminal status | Closed or Cancelled; no further changes allowed |

## 5. User requirements

Fields: **ID · Statement · Type · Source · Rationale · Priority · Dependency · Status · Version · Verification.**

### UR-1 Create a ticket
| Field | Value |
| --- | --- |
| Statement | A requester shall be able to create a ticket with a title, a description, a category and contact information. |
| Type | User, functional |
| Source | Interview Q6, Q7 (RC-1); proposal C1 |
| Rationale | Requests must not get lost in e-mails (Q2, Q5). |
| Priority | Must |
| Dependency | – |
| Status | Baselined in SRS 1.0 (10 Dec); implemented and tested in v1.0 (SR-1, SR-2 ✅); accepted by the client with v1.0 (27 Dec) |
| Version | 0.1 (statement unchanged since) |
| Verification | Acceptance test: a ticket with all fields is created with status New; a ticket with a missing required field is rejected. |

### UR-2 Follow own tickets
| Field | Value |
| --- | --- |
| Statement | A requester shall be able to see the status of their own tickets and shall not be able to see other people's tickets. |
| Type | User, functional |
| Source | Interview Q34, Q36, Q38 (RC-3) |
| Rationale | The client's first priority is "submit and follow requests"; requests are private. |
| Priority | Must |
| Dependency | UR-1 |
| Status | Baselined in SRS 1.0 (10 Dec); implemented as reading by id (SR-3, SR-4 ✅); the ticket list for a requester was removed by CR-4 (client confirmed 24 Dec); accepted by the client with v1.0 (27 Dec) |
| Version | 0.1 (statement unchanged since) |
| Verification | Test: requester A sees their tickets; requests for requester B's ticket return 403. |

### UR-3 Set priority
| Field | Value |
| --- | --- |
| Statement | The IT Unit Manager shall set and change the priority of a ticket (Low, Medium, High, Critical); the requester may only suggest an urgency. |
| Type | User, functional |
| Source | Interview Q10–Q12 (RC-4, RC-5, D-2); document analysis DR-1 |
| Rationale | Users tend to mark every problem as urgent (Q10). |
| Priority | Must |
| Dependency | UR-1 |
| Status | Baselined in SRS 1.0 (10 Dec); implemented in v1.0 (SR-5, SR-6 ✅; SR-14 🟡); accepted by the client with v1.0 (27 Dec) |
| Version | 0.1 (statement unchanged since) |
| Verification | Test: manager changes priority and the change is recorded in history; requester or technician gets 403. |

### UR-4 Assign a technician
| Field | Value |
| --- | --- |
| Statement | Only the IT Unit Manager shall assign or reassign a ticket to a technician. |
| Type | User, functional |
| Source | Interview Q13, Q14, Q16 (RC-6); transition table T1, T3, T15, T16 |
| Rationale | One person controls workload; unavailable technicians' tickets can be moved (Q16). |
| Priority | Must |
| Dependency | UR-1 |
| Status | Baselined in SRS 1.0 (10 Dec); implemented in v1.0 (SR-7, SR-19, SR-20 ✅; SR-8 🟡 – parameterised test open, NFR-2); accepted by the client with v1.0 (27 Dec) |
| Version | 0.1 (statement unchanged since) |
| Verification | Parameterised permission test over the transition table (SR-8). |

### UR-5 Reopen a resolved ticket
| Field | Value |
| --- | --- |
| Statement | The requester or the IT Unit Manager shall be able to reopen a resolved ticket with a reason, at most 2 times in total, and only while the current time is not later than 7 days after resolution. |
| Type | User, functional |
| Source | Interview Q22–Q26 (RC-9, D-4, D-5); transition table T12; document analysis DR-5; review 1 (F4, F5) |
| Rationale | Problems sometimes come back (Q22), but a ticket must not stay open forever. |
| Priority | Must |
| Dependency | UR-4 |
| Status | Confirmed by the client (review 1, F4; review 2, G5, G8 – reason required, same window for the manager). |
| Version | 0.4 |
| Verification | Boundary tests with a fixed `Clock`: 3rd reopen rejected; reopen at exactly 7 days allowed, 1 second later rejected (TDD cycles #3, #4). |

### UR-6 See overdue tickets
| Field | Value |
| --- | --- |
| Statement | The system shall mark a ticket as overdue when the current time is later than its first-response or resolution deadline and that deadline was not met (a ticket that was responded to or resolved on time is not overdue for that deadline; Resolved and Closed tickets are not overdue for resolution). The IT Unit Manager shall see all open and overdue tickets on the dashboard; a Technician shall see only the tickets assigned to them. High and Critical tickets that miss a deadline shall be escalated to the IT Unit Manager (CR-1). |
| Type | User, functional |
| Source | Interview Q27, Q28, Q31, Q32 (RC-10, RC-11); document analysis DR-2, DR-3 |
| Rationale | Some requests take too long and nobody notices (Q2). |
| Priority | Must |
| Dependency | UR-3 (deadlines depend on priority) |
| Status | Confirmed by the client; deadline values in SR-15 (review 1, F1, F8) |
| Version | 1.1 (CR-1) |
| Verification | Boundary tests with a fixed `Clock`: not overdue at the deadline, overdue 1 second later; a ticket resolved before its deadline never becomes overdue; dashboard lists the overdue ticket; a Technician sees only tickets assigned to them, the IT Unit Manager sees all tickets (SR-12). |

### UR-7 Resolve a ticket
| Field | Value |
| --- | --- |
| Statement | The assigned technician shall resolve a ticket by giving a resolution note of at least 20 characters and a resolution category. |
| Type | User, functional |
| Source | Project plan rule 2 (P2); interview Q19; transition table T7; review 2 (G2, G3) |
| Rationale | The requester and the manager must understand what the problem was and how it was fixed (Q19, R2). |
| Priority | Must |
| Dependency | UR-4 |
| Status | Confirmed by the client (review 2) |
| Version | 0.4 |
| Verification | Boundary test: a 19-character note is rejected with 400, a 20-character note is accepted (TDD #2, Aleyna). |

### UR-8 Cancel or close a ticket
| Field | Value |
| --- | --- |
| Statement | A requester shall be able to cancel their own ticket while it is New, giving a reason. After that, only the IT Unit Manager shall close a non-terminal ticket, giving a reason. |
| Type | User, functional |
| Source | Interview Q9, Q18; transition table T2, T11; review 1 (F7); review 2 (G4, G7) |
| Rationale | The IT unit wants to know why a request is no longer needed (R3), and work that has started must not disappear without the manager knowing (R6). |
| Priority | Must |
| Dependency | UR-1, UR-4 |
| Status | Confirmed by the client (review 2) |
| Version | 0.4 |
| Verification | Tests: requester cancels a New ticket with a reason; without a reason → 400; an Assigned ticket → 409; manager force close with a reason is recorded in the history. |

## 6. System requirements

Each system requirement refines one user requirement. Times always come from the injected `Clock`.

| ID | Statement | From |
| --- | --- | --- |
| SR-1 | When a requester submits a ticket with a title, a description, a category and contact information, the system shall save it with status New and the current time from the configured `Clock` as its creation time. | UR-1 |
| SR-2 | The system shall reject a ticket with a missing or invalid required field and return HTTP 400 Bad Request with the name of each invalid field. | UR-1 |
| SR-3 | The system shall allow requesters to view only the tickets they have created. | UR-2 |
| SR-4 | The system shall return HTTP 403 Forbidden when a requester attempts to access a ticket created by another requester. (403 rather than 404 by design, consistent with the other permission errors; implemented in HD-142.) A Technician may read any ticket by its id – technicians need the context to help and to take over reassigned tickets (team decision D33, 24 Dec 2026; current behaviour, no change). | UR-2 |
| SR-5 | The system shall allow only IT Unit Managers to set or modify ticket priority and shall return HTTP 403 Forbidden when a requester or technician attempts this operation. | UR-3 |
| SR-6 | The system shall record every priority change in the ticket history, including the previous priority, the new priority, the user who made the change, and the change time obtained from the configured `Clock`. | UR-3 |
| SR-7 | The system shall allow only IT Unit Managers to assign or reassign tickets to users with the Technician role and shall set the ticket status to Assigned after a successful assignment. | UR-4 |
| SR-8 | The system shall return HTTP 403 Forbidden when a user attempts a status transition without the required role or without the required relation to the ticket (a requester who is not the owner, a technician who is not the assignee). The system shall return HTTP 409 Conflict when a status transition is invalid for the ticket's current status, even if the user has the required role. In both cases, the ticket status shall remain unchanged. When the actor and the transition are allowed but a business rule fails, the system shall return HTTP 400 Bad Request for invalid input (a resolution note shorter than the minimum length) and HTTP 409 Conflict when the ticket's state or history does not allow it (reopen limit reached, 7-day reopen window passed); the status shall remain unchanged. | UR-4 |
| SR-9 | The system shall reject any reopening attempt when a ticket has already been reopened twice, counting reopens by the requester and by the IT Unit Manager together. | UR-5 |
| SR-10 | The system shall allow a resolved ticket to be reopened not later than 7 days after its latest resolution time, using the configured `Clock` as the time source. A new resolution after a reopen restarts the 7-day window (A7, confirmed by the client). | UR-5 |
| SR-11 | The system shall classify a ticket as overdue if its first-response or resolution deadline has passed and the corresponding obligation has not been fulfilled by that deadline. A ticket shall not be classified as overdue at the exact deadline time or if the corresponding obligation was fulfilled on or before the deadline. Resolved, Closed and Cancelled tickets shall not be classified as overdue for resolution (Cancelled is not reachable yet, SR-17). The resolution deadline is the one adjusted for time On Hold (SR-15, CR-2). | UR-6 |
| SR-12 | The system shall allow IT Unit Managers and Technicians to view the dashboard, which shall display the total number and separate lists of open tickets and overdue tickets, with the deadlines of each ticket. For an IT Unit Manager the dashboard shall include all tickets; for a Technician it shall include only the tickets assigned to that Technician. | UR-6 |
| SR-13 | The system shall require a non-empty reason for every reopening and shall record every reopening in the ticket history, including the user who reopened the ticket, the reason and the time obtained from the configured `Clock`. A reopen without a reason shall be rejected with HTTP 400 Bad Request. | UR-5 |
| SR-14 | While a ticket has no priority, the system shall calculate its deadlines as for Medium priority. When the priority changes, the system shall recalculate both deadlines from the ticket's creation time using the new priority; after a reopen, the resolution deadline is recalculated from the reopening time instead (SR-25, A10). | UR-6 |
| SR-15 | The system shall calculate deadlines in calendar hours from the creation time: first response / resolution = Critical 1 h / 8 h, High 4 h / 24 h, Medium 8 h / 72 h, Low 24 h / 120 h. After a reopen, the resolution deadline is recalculated from the reopening time (SR-25, CR-1). Time spent On Hold does not count towards the resolution deadline: the deadline moves by the time On Hold since the deadline start (creation or the latest reopen), and while a ticket is On Hold the time up to now counts as paused (CR-2). The first-response deadline cannot pause in practice, because a ticket can only be On Hold after it was assigned (F-a). | UR-6 |
| SR-16 | The system shall allow the assigned technician to set an In Progress ticket to Resolved only with a resolution note of at least 20 characters and a resolution category; otherwise it shall return HTTP 400 Bad Request and leave the status unchanged. | UR-7 |
| SR-17 | **Deferred – not in v1.0 (CR-6, 24 Dec 2026).** The system shall allow a requester to cancel their own ticket only while its status is New and only with a non-empty reason. A missing reason shall return HTTP 400 Bad Request; any other status shall return HTTP 409 Conflict. | UR-8 |
| SR-18 | **Deferred – not in v1.0 (CR-6, 24 Dec 2026).** The system shall allow the IT Unit Manager to close any non-terminal ticket with a non-empty reason, and shall record the closing in the ticket history with the manager, the reason and the time obtained from the configured `Clock`. A force close without a reason shall be rejected with HTTP 400 Bad Request. | UR-8 |
| SR-19 | The system shall allow only the technician assigned to a ticket to start work on it (Assigned → In Progress), put it on hold, resume it and resolve it. Any other technician shall receive HTTP 403 Forbidden and the status shall remain unchanged. | UR-4, UR-7 |
| SR-20 | When two users update the same ticket at the same time, the system shall save only the first update; the second shall receive HTTP 409 Conflict and change nothing (optimistic locking with a version number). | UR-4 |
| SR-21 | The system shall mark a High or Critical ticket that is New, Assigned or In Progress as escalated when the current time from the configured `Clock` is strictly later than (a) its first-response deadline and the ticket has not been assigned yet (first response = assignment, glossary; stored as `firstRespondedAt`, HD-77), or (b) its resolution deadline. A ticket shall not be escalated exactly at the deadline, while it is On Hold, when it is Resolved, Closed or Cancelled, or when its priority is Medium or Low. Escalation is an event: a ticket is escalated at most once per deadline type (first response, resolution) (A8), and a late first response does not remove the flag (SR-24). Escalation shall not change the ticket status. (CR-1, E1 – E3, E8, E9) | UR-6 |
| SR-22 | The system shall record every escalation in the ticket history with the time from the configured `Clock`, the reason, the type of missed deadline (first response or resolution) and the ticket priority. (CR-1, E4) | UR-6 |
| SR-23 | The dashboard shall list escalated tickets for the IT Unit Manager with ticket ID, priority, escalation reason and escalation time. For a Critical ticket that was escalated for its first-response deadline and then also misses its resolution deadline, the dashboard shall suggest reassignment; the system shall not reassign automatically. A Technician sees the escalated tickets among his own assigned tickets (A11). (CR-1, E5, E7) **Partial in v1.0 (D30):** the escalated tickets are listed with the reason and the time of the latest escalation (HD-152); the reassignment suggestion is a known limitation. | UR-6 |
| SR-24 | An escalation shall stay active until the ticket is resolved, also if the first response or resolution happens after the deadline. The IT Unit Manager shall be able to remove the escalation flag manually; the removal shall be recorded in the ticket history, and the ticket shall not be escalated again for a deadline that was already escalated (A8). (CR-1, E6) | UR-6 |
| SR-25 | When a resolved ticket is reopened, the system shall set a new resolution deadline from the reopening time (time from the configured `Clock`) using the resolution time of the ticket's priority (SR-15). The previous resolution deadline shall be kept in the ticket history and shall no longer apply. A missed new resolution deadline counts as a different deadline for escalation (SR-21). (CR-1, F3) | UR-5, UR-6 |
| SR-26 | The system shall close a Resolved ticket automatically when the current time from the configured `Clock` is strictly later than 7 days after its latest resolution time, and shall record the closing in the ticket history with no user (the system), the reason and that time. A ticket in any other status shall not be changed. At exactly 7 days the ticket stays Resolved and can still be reopened (SR-10); there is no moment when both are possible. (A2, T10) | UR-5, UR-8 |

### Non-functional requirements

| ID | Category | Statement |
| --- | --- | --- |
| NFR-1 | Performance | The dashboard endpoint shall respond within 500 ms at the 95th percentile, measured with 5,000 seeded tickets and 20 concurrent requests in the local Docker Compose environment. **Deviation in v1.0:** not met for the IT Unit Manager (p95 median 535 ms over 3 runs, `docs/nfr/NFR-1.md`, DEF-2); met for a Technician (479 ms). CR-5 (limiting the lists) was rejected (D28). |
| NFR-2 | Security | For 100% of status transitions attempted by a role without permission, the system shall return HTTP 403 and leave the status unchanged, verified by one parameterised test over every cell of the transition matrix. |
| NFR-3 | Usability | At least 4 of 5 test users shall complete the "create a ticket" task without help within 2 minutes, measured with students from another group using a written task card. |
| NFR-4 | Reliability / operations | `/actuator/health` shall return UP within 60 seconds after `docker compose up` on a clean machine, following only the README steps. |
| NFR-5 | Performance | The system shall create a ticket within 1 second for at least 95% of 100 consecutive requests, measured by an integration test using Testcontainers PostgreSQL with 1,000 existing tickets. |
| NFR-6 | Performance | **Removed (CR-4, confirmed by the client on 24 Dec 2026):** ~~The system shall return the ticket list within 1 second for at least 95% of 100 consecutive requests, measured by an integration test using Testcontainers PostgreSQL with 1,000 existing tickets.~~ The MVP has no ticket list; it comes back with a future list feature for UR-2. |
| NFR-7 | Security | The system shall store all user passwords using the BCrypt password-hashing algorithm and shall never store passwords in plain text. |
| NFR-8 | Security | The system shall return HTTP 401 Unauthorized when a request is made to a protected endpoint without valid authentication credentials. |
| NFR-9 | Testability | The system shall use an injectable `Clock` for all time-dependent business rules, allowing tests to provide a fixed clock and verify time-dependent behavior deterministically. |
| NFR-10 | Maintainability | Every change shall maintain at least 80% test coverage for domain business logic, measured by JaCoCo during the CI pipeline. Configured in CI with JaCoCo (HD-96): the build fails below 80 % line coverage in the core packages `ticket.domain` and `ticket.service`. |

## 7. Feasibility

| Aspect | Assessment |
| --- | --- |
| Technical | Feasible. Spring Boot, PostgreSQL, Flyway and Testcontainers are already set up and CI runs on every PR. Time rules are testable through the injected `Clock`. |
| Schedule | Feasible for six weeks if C6 stays "Should" and cards stay ≤ 3 days (risk R2). Six capabilities, four "Must" rules. |
| Operational | The client's top three needs (create and follow, assign and track, see delays) are covered by C1–C5. E-mail and reports are deferred. |
| Main risk | The client cannot yet give exact rules (reopen limit, deadline times, working hours). Mitigation: documented assumptions, open questions for the next client meeting, change log. |

## 8. Assumptions

| # | Assumption | Source | Confirm with client |
| --- | --- | --- | --- |
| A1 | A requester can cancel only while the ticket is New | D-1, T2 | Confirmed (review 1, F7) |
| A2 | A resolved ticket auto-closes 7 days after resolution | D-3, DR-4 | Yes |
| A3 | At most 2 reopens, within 7 days | D-4, UR-5 | Confirmed; manager reopens count too (review 1, F4, F5) |
| A4 | Deadlines use calendar hours | D-6, DR-8 | Confirmed (review 1, F1) |
| A5 | ~~Deadlines do not pause during On Hold in v1~~ – **superseded by CR-2** (implemented 24 Dec 2026, HD-157): time On Hold does not count towards the resolution deadline (SR-15) | D-7, DR-7 | Client wanted a pause (review 2, G1, O3, F1) |
| A6 | Resolution note of at least 20 characters | P2, T7 | Confirmed (review 2, G2) |
| A7 | The 7-day reopen window counts from the latest resolution | Specifications, scenario 2 | Confirmed by the client (17 Dec 2026, `docs/elicitation/a7-a10-answers-raw.md`): a new resolution restarts the window |
| A8 | Escalation happens at most once per deadline type (first response, resolution); a manually removed flag is not set again for the same deadline | CR-1, Esra's review of HD-95 | Confirmed by the client (17 Dec, follow-up F2) |
| A9 | After a reopen, an earlier escalation does not come back; the reopened ticket gets a new resolution deadline from the reopening time (SR-25) | CR-1, Esra's review of HD-95 | Confirmed by the client (17 Dec, follow-up F3) |
| A10 | If the priority of a reopened ticket changes, the resolution deadline is recalculated from the reopening time with the new priority (SR-25 replaces the creation time as the start for resolution); the first-response deadline still counts from the creation time | CR-1, Esra's review of HD-95 | Confirmed by the client (17 Dec 2026, `docs/elicitation/a7-a10-answers-raw.md`): from the latest reopening time with the current priority, not from the time of the priority change |
| A11 | A Technician also sees the escalated tickets among his own assigned tickets on the dashboard (SR-23 names only the IT Unit Manager; SR-12 already limits a Technician to his own tickets) | Esra's question in HD-128 (#97), answered in Sinem's review | Team decision, 22 Dec 2026 (requirements owner); the client was not asked – low risk, consistent with SR-12 |

## 9. Open questions for the next client meeting

All questions from SRS v0.2 and v0.3 were answered in requirements reviews 1 and 2. The On Hold pause (review 2, G1) will be handled as change request CR-2. Still open for the next client review (team assumptions in brackets):

1. Can a technician resolve directly from On Hold? (no – back to In Progress first; decision table T8)
2. Does reassigning an In Progress or On Hold ticket reset it to Assigned? (yes – decision table T15, T16)

Answered on 17 Dec 2026: A7 (window from the latest resolution) and A10 (priority change after a reopen) – `docs/elicitation/a7-a10-answers-raw.md`.

## 10. Specifications, models and traceability

| Item | File |
| --- | --- |
| Form-based specifications (Change ticket status, Reopen ticket) and 3 scenarios | `docs/specifications.md` |
| Decision table (role × current status × target status) | `docs/transition-permissions-draft.md` |
| UML: use case, class, state and sequence diagrams (technician resolves ticket, reopen ticket with the limit failure path, create ticket) | `docs/uml/` |
| Traceability matrix | `docs/traceability.md` |
| Change log (from v1.0) | `docs/change-log.md` |

## 11. Change history

| Version | Date | Change | By |
| --- | --- | --- | --- |
| 0.1 | 2026-12-03 | First draft: introduction, scope, stakeholders, glossary, out of scope, feasibility, 6 user requirements | Sinem |
| 0.1.1 | 2026-12-03 | Review by Esra: UR-6 clarified (met deadlines are not overdue); open questions 8–9 added (deadline before priority is set, meaning of first response) | Sinem |
| 0.2 | 2026-12-09 | Section 6 added: system requirements SR-1 – SR-12 and non-functional requirements NFR-1 – NFR-6; UR-6 now includes Technicians (dashboard access, as in C6); sections 6–10 renumbered to 7–11; UML drafts (state, class, use case) added in docs/uml/ | Sinem |
| 0.2.1 | 2026-12-09 | Review by Esra: NFRs renumbered to match the project plan (NFR-1 – NFR-4 taken from the plan; previous NFR-1 – NFR-6 are now NFR-5 – NFR-10); class diagram: firstRespondedAt, version, DeadlineCalculator; state diagram: note on T13/T14 | Sinem |
| 0.2.2 | 2026-12-10 | Review by Aleyna: resolutionCategory added to Ticket in the class diagram (T7); enum name kept as Status (matches the code); section 10 links the transition table draft | Sinem |
| 0.3 | 2026-12-10 | Requirements review 1 with the client role-player: UR-5 (manager reopen, shared limit), UR-6 and SR-12 (technicians see only their tickets), SR-9 updated; SR-13 – SR-15 added (reopen history, default Medium and recalculation, deadline values); glossary and assumptions A1, A3, A4 confirmed; open questions replaced | Sinem |
| 0.3.1 | 2026-12-10 | SR-8: response codes for business-rule failures (400 for a too-short resolution note, 409 for reopen limit or window), agreed in the HD-62 review with Aleyna | Sinem |
| 0.4 | 2026-12-10 | Requirements review 2: UR-5 (reopen reason, same window for the manager), new UR-7 (resolve) and UR-8 (cancel / close); SR-12 (deadlines on the dashboard) and SR-13 (reopen reason) updated; SR-16 – SR-18 added; A6 confirmed; On Hold pause recorded as future CR-2 (A5); all open questions answered | Sinem |
| 0.4.1 | 2026-12-10 | Review by Aleyna: UR-6 verification covers dashboard visibility; UML state and use case diagrams show manager reopen and the reasons for cancel, reopen and force close | Sinem |
| 0.4.2 | 2026-12-10 | Section 10: traceability matrix added as `docs/traceability.md` | Sinem |
| 0.4.3 | 2026-12-10 | Review by Aleyna (HD-73): SR-8 covers the owner / assignee relation; SR-19 added (only the assigned technician starts, holds, resumes and resolves – T4 – T7) | Sinem |
| 1.0 | 2026-12-10 | **Baseline.** SR-20 added (concurrent updates, plan rule 7); SR-18 states 400 for a missing reason (HD-62 v0.6 review); section 10 lists specifications, scenarios, decision table, UML, traceability and change log; A7 added | Sinem |
| 1.0.1 | 2026-12-10 | Review by Aleyna (HD-74): section 9 lists the three remaining team assumptions (A7, T8, T15/T16) | Sinem |
| 1.0.2 | 2026-12-17 | Section 10: sequence diagrams added (`docs/uml/seq-resolve-ticket.puml`, `docs/uml/seq-reopen-ticket.puml`, `docs/uml/seq-create-ticket.puml`); no requirement changed | Sinem |
| 1.1 | 2026-12-17 | **CR-1 (priority-based escalation)** approved by the client role-player: UR-6 extended; SR-21 – SR-24 added. Client clarifications: escalation goes to the IT Unit Manager only (no new role), "Open" means any active status (`docs/change-requests/CR-1-impact.md`, O1 – O3) | Sinem |
| 1.1.1 | 2026-12-17 | Review by Esra (HD-95): SR-21 – only active statuses, first response = assignment, escalation as a once-per-deadline event; SR-23 "second deadline" spelled out; SR-24 late response does not remove the flag; assumptions A8, A9 | Sinem |
| 1.1.2 | 2026-12-17 | Client follow-up (F1 – F3): A8 confirmed; A9 decided – new SR-25 (new resolution deadline after reopen); SR-15 note on reopen. CR-2: both deadlines pause while On Hold (change log) | Sinem |
| 1.1.3 | 2026-12-17 | Review by Esra (HD-95): header version; SR-14 note and A10 – priority change after a reopen recalculates the resolution deadline from the reopening time | Sinem |
| 1.1.4 | 2026-12-17 | Scenario 3 revised for CR-1 (High ticket, escalation step, acceptance criteria AC3.1 – AC3.6 in `docs/specifications.md`); CR-3 (technician workload limit) proposed in the change log, waiting for the client – no requirement changed | Sinem |
| 1.1.5 | 2026-12-17 | Client confirmed A7 and A10 in writing (`docs/elicitation/a7-a10-answers-raw.md`): SR-10 counts the window from the latest resolution; A10 confirmed; section 9 – two questions left (T8, T15/T16) | Sinem |
| 1.1.6 | 2026-12-19 | SR-26 added for auto-close (HD-116). No new rule: A2 (confirmed) and T10 were in the baseline, but no system requirement covered them, so the trace from T10 to a test was missing | Sinem |
| 1.1.7 | 2026-12-22 | Clarifications from reviews, no new rule (HD-148): SR-4 – 403 rather than 404 by design (HD-142); SR-11 – Cancelled tickets are not overdue for resolution either (HD-126 decision); SR-23 – a Technician sees his own escalated tickets (new assumption A11, HD-128); NFR-10 – JaCoCo is configured (HD-96). Change-log drafts CR-4 and CR-5 for the 24 Dec meeting | Sinem |

| 1.1.8 | 2026-12-24 | CR-2 implemented (HD-157, TDD #9): A5 superseded; SR-15 – time On Hold does not count towards the resolution deadline, the first-response deadline cannot pause in practice (F-a); SR-11 – overdue uses the adjusted deadline | Sinem |
| 1.1.9 | 2026-12-24 | Team meeting 24 Dec (`docs/meetings/2026-12-24-team.md`): SR-17 / SR-18 deferred (CR-6, D26); NFR-6 removed (CR-4, D27, client confirmed); NFR-1 deviation for the manager (CR-5 rejected, D28); T9 cut (D29); SR-23 partial until HD-152 (D30); SR-4 – technicians may read any ticket by id (D33); out-of-scope table updated | Sinem |
| 1.2 | 2026-12-26 | Release v1.0: scope sentence – which changes the history records (D32); SR-23 – reason and latest escalation time done (HD-152); out of scope – no history for start and ordinary assignment; no new rule | Sinem |
| 1.2.1 | 2026-12-27 | Status fields of UR-1 – UR-4 updated (baselined, implemented, accepted with v1.0); no requirement changed | Sinem |