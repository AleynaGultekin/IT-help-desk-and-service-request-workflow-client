# Project Proposal – Group 9

**Topic 4: IT Help Desk and Service Request Workflow**\
**Method:** Kanban\
**Date:** 3 December 2026

## 1. Team and method

| Member | Student ID | Process / tool ownership | Domain rules |
| --- | --- | --- | --- |
| Aleyna Gültekin | 220315013 | Kanban board, process policies, flow metrics | Role-based transitions, resolution criteria, assignment, Spring Security |
| Esra Sepik | 220315015 | CI/CD, Docker, releases | Deadlines and overdue, `Clock`, escalation, dashboard |
| Sinem Tanrıver | 220315073 | Requirements, elicitation, SRS, UML | Ticket creation and classification, reopen limit, auto-close |

All three of us write requirements, tests and code, and review each other's pull requests.

We use **Kanban**, the method allowed for a three-person team. It also fits the product: a help desk ticket moves through clear stages, just like a card on our board.

- **Board:** Backlog → Ready → In Progress → Review → Done
- **WIP limits:** Ready 4, In Progress 3 (one per person), Review 2
- **Policies:** each column has written entry and exit rules, and we have a shared Definition of Done.
- **Metrics:** we record WIP, throughput, cycle time and work item age every week.
- **XP practices:** test-driven development (Red → Green → Refactor) for business rules, and at least one pairing session per week.
- **Meetings:** as set in `docs/working-agreement.md` (team meetings where we walk the board, review the metrics and choose one improvement), plus a weekly meeting with the client role-player.

## 2. Client, problem and value

**Client (simulated):** the IT unit of a university. The client role is played by a student from outside the team.

**Problem:** Students and staff ask for IT help by e-mail, phone or by walking into the office. There is no single place where requests are tracked. In our first interview the client said that e-mails get forgotten, nobody knows whether someone is already working on a problem, and some requests take too long.

**Value:** A ticket system gives every request an owner, a status and a deadline. Requesters can follow their own tickets, and the manager can see open and overdue work in one place. The client wants three things first: (1) submitting and following requests, (2) assigning them and tracking progress, and (3) seeing delayed requests.

## 3. System boundary, capabilities and deferred features

**Inside the system:** tickets, users with roles (Requester, Technician, Manager), status changes, deadlines and the dashboard.\
**Outside the system:** e-mail, campus login (SSO) and the equipment being repaired. Users are seeded test accounts and all data is synthetic.

| # | Capability | Used by | Priority |
| --- | --- | --- | --- |
| C1 | Create a ticket (title, description, category, contact information) | Requester | Must |
| C2 | Classify and prioritise (Low / Medium / High / Critical) | Manager | Must |
| C3 | Assign and reassign a technician | Manager | Must |
| C4 | Role-based status changes, including a reopening limit | All roles | Must |
| C5 | Response and resolution deadlines, overdue detection | System | Must |
| C6 | Dashboard of open and overdue tickets | Manager, Technician | Should |

**Deferred (out of scope for this project):** external e-mail integration, automatic machine diagnosis, report export.

## 4. Stakeholders

| Stakeholder | Goal | Possible conflict | Decision authority |
| --- | --- | --- | --- |
| Requester (student / staff) | Get the problem solved quickly and see its status | Wants every request treated as urgent | Can suggest urgency, reopen own ticket |
| IT Technician | Clear assignments and enough information to work | Does not want to be overloaded | Updates status of assigned tickets |
| IT Unit Manager | Control workload and meet deadlines | Balances requesters' urgency against team capacity | Sets priority, assigns, final decisions |
| Department secretaries, lecturers, university administration (affected, not users) | IT problems in their units solved without delay | Not represented directly in the system | None in the system |

## 5. Risks

Main risks are listed below; the full risk register with owner, likelihood and impact is kept in `docs/risks.md`.

| Risk | Impact | Mitigation |
| --- | --- | --- |
| Rules stay unclear (reopen limit, deadlines) | Tests and code have to be rewritten | Confirm open decisions at the weekly client meeting; record changes in a change log |
| A three-person team loses a member for some days | Cards get blocked | Small cards (≤ 3 days), pairing, every PR reviewed by another member |
| Time-based rules are hard to test | Flaky tests | All code reads time from an injected `Clock`; tests use a fixed clock |
| Database behaviour differs between test and production setups | Bugs found late | Integration tests run against the same PostgreSQL version with Testcontainers |

## 6. Technology stack

Java 21, Spring Boot, Spring Security, JUnit 5, Testcontainers, Maven, PostgreSQL, Flyway, Docker Compose, GitHub Actions (CI) and Jira (Kanban board).

## 7. Candidate requirements, scenario and testable rule

These come from our first client interview (`docs/elicitation/interview-1-notes.md`). They will be refined in the SRS.

**Candidate requirements**

- **RC-1:** The system shall allow a requester to create a ticket with a title, description, category and contact information.
- **RC-6:** The system shall allow only the IT Unit Manager to assign or reassign a ticket to a technician.
- **RC-11:** The system shall mark a ticket as overdue when the current time is later than its first-response or resolution deadline (a ticket is not overdue at the exact deadline time) and show it on the manager dashboard.

**Scenario – normal flow**

1. A student opens a ticket: "No internet connection in the library", category *Network*.
2. The manager sets the priority to *High* and assigns the ticket to a technician. The status becomes *Assigned*.
3. The technician starts work (*In Progress*), fixes the problem and resolves the ticket with a resolution note (*Resolved*).
4. The student confirms that the problem is solved, and the ticket is *Closed*.

**Testable rule – reopening limit** (proposed by the team, to be confirmed with the client)

> Given a ticket that was resolved 3 days ago and has already been reopened twice,
> when the requester tries to reopen it again,
> then the system rejects the request with a reopen-limit error and the status stays *Resolved*.

## 8. Feedback plan

- **Weekly client meeting:** we show progress and confirm open decisions, starting with reopening rules and deadline times per priority.
- **Week 2:** we show a first screen/API draft to the client role-player (prototype evaluation).
- **Requirements review:** the client reviews the SRS, and we record each problem found and the decision taken.
- **Change log:** every change request is recorded with its reason, the requirements it affects, its impact and the decision.
- **Acceptance:** at the end, the client runs the main scenarios and we record the results.
- **Independent review:** a student from another group sets up the system from the README without our help (Week 5), and the client role-player (from outside the team) reviews the requirements and acceptance results.
