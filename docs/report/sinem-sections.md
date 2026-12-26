# Final report – Requirements, change management, UML, traceability and evidence index

**Author:** Sinem Tanrıver (requirements owner; domain: ticket creation and classification, reopen limit and window, auto-close) · **Card:** HD-173 · **Decision:** D36 (24 Dec 2026)

Every statement links to its evidence in the repository.

> **Draft skeleton (26 Dec).** Each section lists the facts, numbers and evidence. TODO (Sinem): write a short paragraph in my own words under each list; keep the tables. Final numbers are checked on 28 Dec before the v1.0 tag.

## 1. Elicitation: how the requirements were found

- **Interview** with the client role-player (IT Unit Manager of a university IT unit), 3 Dec: questions prepared in English, written answers kept unchanged. Evidence: `docs/elicitation/interview-1-questions.md`, `interview-1-answers-raw.md`, `interview-1-notes.md`.
- **Document analysis** of published university IT service-level pages: candidate rules for deadlines and priorities. Evidence: `docs/elicitation/document-analysis.md`.
- **Requirements reviews 1 and 2** with the client, 10 Dec: open questions answered, assumptions confirmed (A1, A3, A4, A6), UR-7 / UR-8 added. Evidence: `docs/elicitation/requirements-review-1.md`, `requirements-review-2.md`.
- **Follow-ups in writing:** F1 – F3 and A7 / A10 on 17 Dec (`docs/elicitation/a7-a10-answers-raw.md`), CR-4 on 24 Dec (`docs/elicitation/cr4-answer-raw.md`, screenshot in `docs/evidence/`).

TODO paragraph: why we combined an interview with a document analysis; what the client changed in the reviews (e.g. reopen reason, same window for the manager, the On Hold pause that became CR-2).

## 2. The SRS

- Structure: introduction, scope and out of scope, stakeholders (goal, conflict, decision authority), glossary, 8 user requirements (UR-1 – UR-8), 26 system requirements (SR-1 – SR-26), 10 NFRs, assumptions A1 – A11, feasibility, change history. Evidence: `docs/SRS.md`.
- Versions: v0 (3 Dec) → reviews → **baseline 1.0 (10 Dec)** → 1.1.x through the change log → **1.1.9 (24 Dec)**; final version row on 28 Dec.
- Testable wording: boundaries in the text (e.g. "strictly after", "not later than 7 days", 19 vs 20 characters), HTTP codes per rule (SR-8: 403 / 409 / 400), time from the configured `Clock`.
- Decisions recorded as assumptions or notes, not hidden: SR-4 "403 rather than 404 by design", D33 (technicians read any ticket by id), A11 (technician sees own escalated tickets).

TODO paragraph: what made a requirement testable for us; one example of a vague first version and its final testable form.

## 3. Change management

| CR | Change | Decision | Status |
|---|---|---|---|
| CR-1 | Priority-based escalation (the change challenge) | Approved by the client, 17 Dec | Implemented (HD-112, HD-115, HD-124, HD-131, HD-149, HD-152) |
| CR-2 | On Hold pauses the resolution deadline | Approved by the client | Implemented (HD-157, pair Sinem + Esra; history-based, no migration) |
| CR-3 | Max. 5 active tickets per technician | Team, 17 Dec | Rejected – scope (forecast) |
| CR-4 | Remove NFR-6 (ticket list) | Team (D27) + client, 24 Dec | Accepted – NFR-6 removed |
| CR-5 | Limit the dashboard lists (NFR-1) | Team (D28), 24 Dec | Rejected – NFR-1 recorded as a deviation |
| CR-6 | Defer cancel / force close (SR-17, SR-18), cut T9 | Team (D26, D29), 24 Dec | Accepted – deferred |

- Every CR has requester, reason, affected requirements, impact, decision and status (`docs/change-log.md`); impact analyses in `docs/change-requests/` (CR-2 by Esra, CR-3 questions).
- CR-2 changed an implemented rule (A5 superseded); the existing tests were listed before the change (CR-2 impact, section 5).

TODO paragraph: how a change request flowed (client → change log → impact → SRS version → cards → traceability); what we learned from rejecting CR-3 and CR-5 instead of building them.

## 4. Specifications and acceptance tests

- Three scenarios with Given / When / Then criteria (`docs/specifications.md`): 1 normal flow, 2 reopen limit and window, 3 missed deadline, escalation and concurrent assignment (AC3.1 – AC3.6).
- All three automated over real HTTP: `Scenario1AcceptanceTest` (HD-141), `Scenario2AcceptanceTest` (HD-144, mine – 4 tests incl. the window boundary on the last second), `Scenario3AcceptanceTest` (HD-161, HD-152). Overview: `docs/acceptance-tests.md`.
- Specifications updated when the rules changed: AC3.6 after CR-2 (HD-158), AC3.2 with the 5-minute job (HD-165), scenario 1 step 6 after T9 was cut.

TODO paragraph: why acceptance tests were written after the features (and why a failure there counts as a defect).

## 5. UML

| Diagram | File | Last change |
|---|---|---|
| Use cases | `docs/uml/use-cases.puml` | baseline |
| Domain classes | `docs/uml/domain-classes.puml` | CR-2: no `onHoldSince` / `totalOnHold`, `timeOnHold` (HD-158) |
| Ticket states (T1 – T16) | `docs/uml/ticket-states.puml` | v1.3 – T2 / T11 deferred, T9 cut (HD-162) |
| Sequence: create, reopen, resolve | `docs/uml/seq-*.puml` | reopen v1.2, resolve v1.1 – SecurityConfig 403, version 409 (HD-136) |

- Every change after the baseline is in `docs/uml/CHANGES.md` with the card that caused it; the diagrams follow the code, not the other way round (e.g. planned fields removed when CR-2 was built differently).

TODO paragraph: one place where drawing the diagram found a gap (e.g. terminal states, who triggers T9, the check order in the reopen sequence).

## 6. Traceability

- Matrix: UR → SR → Jira card → test → commit → PR → status (`docs/traceability.md`).
- **Final status (to be checked on 28 Dec):** system requirements 20 ✅ / 4 🟡 / 0 ⏳ / 2 deferred of 26; NFRs 4 ✅ / 2 🟡 / 3 ⏳ / 1 removed.
- The 🟡 rows and why: SR-8 (parameterised decision-table test, NFR-2), SR-12, SR-14, SR-23 (reassignment hint, D30) – TODO: check each on 28 Dec.
- Process rule D24: only I edit the summary line; everyone edits only their own rows (three merge conflicts on 22 Dec before the rule).
- Counts are recounted from the status column of the rows, not shifted by hand (lesson from HD-151, where an old summary had missed three updates).

TODO paragraph: how the matrix was used during the project (finding gaps such as SR-19 start, SR-7, SR-20 version) rather than filled in at the end.

## 7. My non-functional requirement: NFR-3 usability

- Rule: at least 4 of 5 users create a ticket without help within 2 minutes, written task card.
- Result, 26 Dec: **5 / 5** within 120 s without help (41 – 100 s, median 58 s), mean SUS **94**. Evidence: `docs/usability/NFR-3-usability-test.md`, `docs/evidence/2026-12-26-nfr3-tickets.txt`.
- Two earlier attempts that day did not follow the protocol and are written down as not used; the valid session was the participants' third use (learning effect) – stated as a limitation.
- Findings for later: description and title help texts, English UI.

TODO paragraph: in my own words – what went wrong in the first two attempts, why we wrote them down, and why the result still holds (the SRS rule does not require a first use).

## 8. My TDD and domain work (short)

| Card | Requirement | What |
|---|---|---|
| HD-55 | SR-9 | `ReopenPolicy`, TDD #3 |
| HD-105, HD-113 | SR-8 – SR-10, SR-13 | reopen: owner / manager, reason, limit 2, 7-day window, history |
| HD-116, HD-119 | SR-26 | auto-close after the window, nightly job (TDD #7) |
| HD-123 | SR-19 | hold / resume, only the assignee |
| HD-127, HD-131 | SR-25 | new resolution deadline after a reopen; escalation after a reopen |
| HD-155 | SR-19 | a planned guard test turned red: `start` had no assignee check (DEF-8) |
| HD-157 | CR-2 | pair with Esra (I drove prep – Green 2) |
| HD-171 | SR-2 | guard tests for every required field – written by me without AI code |

TODO paragraph: one cycle I can explain step by step at the defence (Red output, Green line, why).

## 9. AI use in my part

TODO (in my own words, honestly, like Aleyna's section 7): which parts the assistant wrote (scripts for docs, many tests and Green changes as terminal commands, review wording), what I ran and checked myself, where it was wrong (e.g. SR-13 overstated in my meeting prep), and that from 26 Dec I wrote the SR-2 tests myself. All uses are logged in `docs/ai-usage.md`.

## 10. Evidence index

| What the assignment asks for | Where it is |
|---|---|
| Proposal | `docs/proposal.md` |
| Elicitation (2 techniques) | `docs/elicitation/` |
| SRS with URs, SRs, NFRs | `docs/SRS.md` |
| Change requests (≥ 2 real, one changing an implemented rule) | `docs/change-log.md`, `docs/change-requests/` (CR-1, CR-2) |
| Specifications / acceptance criteria | `docs/specifications.md`, `docs/acceptance-tests.md` |
| UML | `docs/uml/`, `docs/uml/CHANGES.md` |
| Traceability | `docs/traceability.md` |
| TDD records | `docs/tdd/HD-*.md` |
| Pairing | `docs/pairing-log.md` |
| NFR measurements | `docs/nfr/`, `docs/usability/NFR-3-usability-test.md` |
| Fault injection | `docs/fault-injection.md` |
| Defect log | `docs/defect-log.md` |
| Releases, deploy, rollback | `docs/releases/`, `docs/deploy.md` |
| Kanban process and metrics | `docs/kanban-policies.md`, `docs/working-agreement.md`, `docs/flow-metrics.md` |
| Meetings and decisions | `docs/meetings/` |
| Risks | `docs/risks.md` |
| AI use | `docs/ai-usage.md` |
| Install test | `docs/install-test/install-test-protocol.md` – TODO: result or "not run before v1.0" |

TODO: check on 28 Dec that every path exists (`ls` each one) and add anything the instructor's checklist names that is missing.
