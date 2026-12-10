# Software Requirements Specification – IT Help Desk

**Group 9 – Topic 4: IT Help Desk and Service Request Workflow**\
**Version:** 0.2 (draft, Week 2)\
**Owner:** Sinem Tanrıver (requirements); sections 2–3 to be reviewed by the whole team\
**Status:** Draft. The baseline (v1.0) is planned for Week 2, after a requirements review with the client role-player.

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

- **Inside:** tickets, users with roles (Requester, Technician, Manager), status changes and their history, deadlines, the dashboard.
- **Outside:** e-mail, campus login (SSO), the equipment being repaired. Users are seeded test accounts; all data is synthetic. Time is read from an injected `Clock`.

### 2.3 Out of scope

| Item | Reason |
| --- | --- |
| External e-mail integration (creating tickets from e-mail, notifications) | Deferred in the proposal; not needed for the core workflow |
| Automatic machine diagnosis | Deferred in the proposal |
| Report export (PDF / Excel) | Deferred in the proposal; the dashboard covers the client's first need |
| Working-hours calendar for deadlines | v1 uses calendar hours (decision D-6); see document analysis DR-8 |
| Real campus login (SSO) | Users are simulated with Spring Security and seeded accounts |

## 3. Stakeholders

| Stakeholder | Goal | Possible conflict | Decision authority | Communication |
| --- | --- | --- | --- | --- |
| Requester (student / staff) | Get the problem solved quickly and follow its status | Wants every request treated as urgent; wants to reopen without limits | Suggests urgency; confirms or reopens own ticket | Through the system |
| IT Technician | Clear assignments and enough information to work | Does not want to be overloaded; wants to pause the clock while waiting | Updates status of assigned tickets | Through the system |
| IT Unit Manager (client) | Control workload, meet deadlines, see delays | Requester urgency vs team capacity | Sets priority, assigns, force-closes; final say on rules | Weekly client meeting (role-player) |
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
| First response | The moment a technician is assigned to the ticket (document analysis DR-3; assumption – see open question 9) |
| Resolution | The moment the technician sets the ticket to Resolved |
| Deadline | The latest time for first response or resolution, calculated from creation time and priority (behaviour before a priority is set and after it changes – see open question 8) |
| Overdue | A ticket whose current time is later than a deadline that has not been met. Exactly at the deadline is not overdue. |
| On Hold | Work is paused, e.g. waiting for the requester or a part |
| Reopen | The requester moves a Resolved ticket back to Assigned because the problem is not solved |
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
| Status | Proposed |
| Version | 0.1 |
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
| Status | Proposed |
| Version | 0.1 |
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
| Status | Proposed |
| Version | 0.1 |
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
| Status | Proposed |
| Version | 0.1 |
| Verification | Parameterised permission test over the transition table (SR-8). |

### UR-5 Reopen a resolved ticket
| Field | Value |
| --- | --- |
| Statement | The requester shall be able to reopen their resolved ticket at most 2 times, and only while the current time is not later than 7 days after resolution. |
| Type | User, functional |
| Source | Interview Q22–Q26 (RC-9, D-4, D-5); transition table T12; document analysis DR-5 |
| Rationale | Problems sometimes come back (Q22), but a ticket must not stay open forever. |
| Priority | Must |
| Dependency | UR-4 |
| Status | **Assumption – to confirm.** The client was unsure about the limit (Q23, Q24); no reviewed university limits the number of reopens. |
| Version | 0.1 |
| Verification | Boundary tests with a fixed `Clock`: 3rd reopen rejected; reopen at exactly 7 days allowed, 1 second later rejected (TDD cycles #3, #4). |

### UR-6 See overdue tickets
| Field | Value |
| --- | --- |
| Statement | The system shall mark a ticket as overdue when the current time is later than its first-response or resolution deadline and that deadline was not met (a ticket that was responded to or resolved on time is not overdue for that deadline; Resolved and Closed tickets are not overdue for resolution). The IT Unit Manager and Technicians shall see open and overdue tickets on the dashboard. |
| Type | User, functional |
| Source | Interview Q27, Q28, Q31, Q32 (RC-10, RC-11); document analysis DR-2, DR-3 |
| Rationale | Some requests take too long and nobody notices (Q2). |
| Priority | Must |
| Dependency | UR-3 (deadlines depend on priority) |
| Status | Proposed; deadline values per priority to confirm (document analysis section 4) |
| Version | 0.1 |
| Verification | Boundary tests with a fixed `Clock`: not overdue at the deadline, overdue 1 second later; a ticket resolved before its deadline never becomes overdue; dashboard lists the overdue ticket. |

## 6. System requirements

Each system requirement refines one user requirement. Times always come from the injected `Clock`.

| ID | Statement | From |
| --- | --- | --- |
| SR-1 | When a requester submits a ticket with a title, a description, a category and contact information, the system shall save it with status New and the current time from the configured `Clock` as its creation time. | UR-1 |
| SR-2 | The system shall reject a ticket with a missing or invalid required field and return HTTP 400 Bad Request with the name of each invalid field. | UR-1 |
| SR-3 | The system shall allow requesters to view only the tickets they have created. | UR-2 |
| SR-4 | The system shall return HTTP 403 Forbidden when a requester attempts to access a ticket created by another requester. | UR-2 |
| SR-5 | The system shall allow only IT Unit Managers to set or modify ticket priority and shall return HTTP 403 Forbidden when a requester or technician attempts this operation. | UR-3 |
| SR-6 | The system shall record every priority change in the ticket history, including the previous priority, the new priority, the user who made the change, and the change time obtained from the configured `Clock`. | UR-3 |
| SR-7 | The system shall allow only IT Unit Managers to assign or reassign tickets to users with the Technician role and shall set the ticket status to Assigned after a successful assignment. | UR-4 |
| SR-8 | The system shall return HTTP 403 Forbidden when a user attempts a status transition without the required role. The system shall return HTTP 409 Conflict when a status transition is invalid for the ticket's current status, even if the user has the required role. In both cases, the ticket status shall remain unchanged. | UR-4 |
| SR-9 | The system shall reject any reopening attempt when a ticket has already been reopened twice. | UR-5 |
| SR-10 | The system shall allow a resolved ticket to be reopened not later than 7 days after its resolution time, using the configured `Clock` as the time source. | UR-5 |
| SR-11 | The system shall classify a ticket as overdue if its first-response or resolution deadline has passed and the corresponding obligation has not been fulfilled by that deadline. A ticket shall not be classified as overdue at the exact deadline time or if the corresponding obligation was fulfilled on or before the deadline. Resolved and Closed tickets shall not be classified as overdue for resolution. | UR-6 |
| SR-12 | The system shall allow IT Unit Managers and Technicians to view the dashboard, which shall display the total number and separate lists of open tickets and overdue tickets. | UR-6 |

### Non-functional requirements

| ID | Category | Statement |
| --- | --- | --- |
| NFR-1 | Performance | The dashboard endpoint shall respond within 500 ms at the 95th percentile, measured with 5,000 seeded tickets and 20 concurrent requests in the local Docker Compose environment. |
| NFR-2 | Security | For 100% of status transitions attempted by a role without permission, the system shall return HTTP 403 and leave the status unchanged, verified by one parameterised test over every cell of the transition matrix. |
| NFR-3 | Usability | At least 4 of 5 test users shall complete the "create a ticket" task without help within 2 minutes, measured with students from another group using a written task card. |
| NFR-4 | Reliability / operations | `/actuator/health` shall return UP within 60 seconds after `docker compose up` on a clean machine, following only the README steps. |
| NFR-5 | Performance | The system shall create a ticket within 1 second for at least 95% of 100 consecutive requests, measured by an integration test using Testcontainers PostgreSQL with 1,000 existing tickets. |
| NFR-6 | Performance | The system shall return the ticket list within 1 second for at least 95% of 100 consecutive requests, measured by an integration test using Testcontainers PostgreSQL with 1,000 existing tickets. |
| NFR-7 | Security | The system shall store all user passwords using the BCrypt password-hashing algorithm and shall never store passwords in plain text. |
| NFR-8 | Security | The system shall return HTTP 401 Unauthorized when a request is made to a protected endpoint without valid authentication credentials. |
| NFR-9 | Testability | The system shall use an injectable `Clock` for all time-dependent business rules, allowing tests to provide a fixed clock and verify time-dependent behavior deterministically. |
| NFR-10 | Maintainability | Every change shall maintain at least 80% test coverage for domain business logic, measured by JaCoCo during the CI pipeline. (JaCoCo is not yet configured; to be added to CI.) |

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
| A1 | A requester can cancel only while the ticket is New | D-1, T2 | Yes (open question 1 in transition table) |
| A2 | A resolved ticket auto-closes 7 days after resolution | D-3, DR-4 | Yes |
| A3 | At most 2 reopens, within 7 days | D-4, UR-5 | Yes |
| A4 | Deadlines use calendar hours | D-6, DR-8 | Yes |
| A5 | Deadlines do not pause during On Hold in v1 | D-7, DR-7 | Yes – likely change request |
| A6 | Resolution note of at least 20 characters | P2, T7 | Yes (open question 7) |

## 9. Open questions for the next client meeting

Combined from interview notes (section 4), document analysis (section 5) and the transition table:

1. Deadline times per priority – do you accept the proposed table?
2. Working hours or all hours for deadlines?
3. Should the clock pause while waiting for the requester? For a vendor?
4. Is "2 reopens within 7 days" acceptable? Should reopening need a reason?
5. Can a requester cancel an Assigned ticket before work starts?
6. Can a manager reopen, and does it count toward the limit?
7. Minimum length for the resolution note?
8. A ticket gets its priority from the manager after it is created. Which deadline applies while it is New with no priority (e.g. a default of Medium)? If the priority changes later, are the deadlines recalculated from the creation time?
9. Is the first-response deadline met when the manager assigns a technician, or only when the technician starts work (In Progress)?

## 10. Still to come (Week 2 → v1.0)

Form-based specifications, decision table (draft: `docs/transition-permissions-draft.md`), detailed scenarios, traceability matrix.

## 11. Change history

| Version | Date | Change | By |
| --- | --- | --- | --- |
| 0.1 | 2026-12-03 | First draft: introduction, scope, stakeholders, glossary, out of scope, feasibility, 6 user requirements | Sinem |
| 0.1.1 | 2026-12-03 | Review by Esra: UR-6 clarified (met deadlines are not overdue); open questions 8–9 added (deadline before priority is set, meaning of first response) | Sinem |
| 0.2 | 2026-12-09 | Section 6 added: system requirements SR-1 – SR-12 and non-functional requirements NFR-1 – NFR-6; UR-6 now includes Technicians (dashboard access, as in C6); sections 6–10 renumbered to 7–11; UML drafts (state, class, use case) added in docs/uml/ | Sinem |
| 0.2.1 | 2026-12-09 | Review by Esra: NFRs renumbered to match the project plan (NFR-1 – NFR-4 taken from the plan; previous NFR-1 – NFR-6 are now NFR-5 – NFR-10); class diagram: firstRespondedAt, version, DeadlineCalculator; state diagram: note on T13/T14 | Sinem |
| 0.2.2 | 2026-12-10 | Review by Aleyna: resolutionCategory added to Ticket in the class diagram (T7); enum name kept as Status (matches the code); section 10 links the transition table draft | Sinem |
