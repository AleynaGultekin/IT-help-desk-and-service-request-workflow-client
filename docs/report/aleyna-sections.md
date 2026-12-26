# Final report – Process, Kanban, flow metrics, improvements, transitions, security and assignment

**Author:** Aleyna Gültekin (process and Kanban owner; domain: role-based transitions, Spring Security, assignment) · **Card:** HD-170 · **Decision:** D36 (24 Dec 2026)

Every statement links to its evidence in the repository.

> **Draft skeleton (26 Dec).** Each section lists the facts, numbers and evidence. TODO (Aleyna): turn the bullets into short paragraphs in my own words; keep the tables. Week 4 numbers are filled in on 28 Dec.

## 1. Process: Kanban board, WIP limits and policies

- Board (Jira, project HD): Backlog → Ready → In Progress → Review → Done. WIP limits: Ready 4, In Progress 3 (one per person), Review 2. Entry / exit rule per column. Evidence: `docs/kanban-policies.md`, `docs/working-agreement.md`.
- Work item = story, bug or technical task, ≤ 3 days; bigger cards are split. Blocked rule (flag + comment, meeting if > 1 day). WIP violation rule (reason as comment, reviewed weekly).
- Definition of Done: 6 items from 3 Dec; item 7 added on 24 Dec (D34: `verify` without `DEMO_*` before code / test / build PRs, after DEF-6).
- Git rules tied to the board: one branch per card, `HD-<n>:` commits, PR + CI + 1 approval, merge commits only (TDD history kept), third member reviews paired work.
- Meetings: kick-off 3 Dec; team meetings 10, 17 and 24 Dec (notes in `docs/meetings/`, rotating note taker, D11). Decisions numbered D1 – D37.
- Policy changes were made in meetings and dated: working agreement v1.0 (3 Dec) → v1.1 (10 Dec) → v1.2 (24 Dec); kanban policies 1.0 → 1.1.
- TODO (Aleyna): one paragraph on why Kanban fits a 3-person team and a ticket workflow, and what we would keep.

## 2. Flow metrics (weeks 1–4) and forecast

| Week | Dates | Throughput | Cycle time | WIP (end of week) | WIP violations |
|---|---|---|---|---|---|
| 1 | 1–7 Dec | 21 | same day (Jira ≈ 50 min) | 0 | 1 (tooling: CSV imported twice, 20/3) |
| 2 | 8–14 Dec | 28 | < 1 day (≈ 2–14 h) | 1 | 1 (Review 5/2, 9 Dec) |
| 3 | 15–21 Dec | 48 (Esra 18, Sinem 17, Aleyna 13) | mostly < 1 day (peak ≈ 37 h) | 1 | 3 (each 3/2 for minutes, 17 Dec) |
| 4 | 22–28 Dec | TODO 28 Dec (17 by 24 Dec 11:20) | TODO | TODO | TODO |

- Sources: JQL `status CHANGED TO Done DURING (…)`, Jira Cycle Time report, screenshots in `docs/evidence/`. Definitions in `docs/flow-metrics.md`.
- Reading: throughput depends on card size – Week 1 was setup cards, Weeks 2–3 mixed TDD cards (1–2 days) with small document cards; so throughput is used as a range, not a fixed rate.
- Forecast (17 Dec): ≈ 40 card-sized items left; at 20–25 cards / week it fits with no buffer, at the TDD-card pace (8–12 / week) it takes 3–5 weeks. Update 21 Dec: ≈ 21 items, inflow ≈ outflow.
- What the forecast changed: CR-3 rejected (17 Dec); SR-17 / SR-18 deferred (CR-6), NFR-6 removed (CR-4), confirm transition cut, scope freeze from 24 Dec (D25–D29).
- TODO (Aleyna): one paragraph on what the metrics told us and what we did with them.

## 3. Process improvements with before / after

| # | Problem (metric) | Action | Before | After | Kept? |
|---|---|---|---|---|---|
| I-1 | Review bottleneck: Review 5/2 on 9 Dec | First 30 min of each day for reviews; no card into a full Review (D8, 10 Dec) | Review 5/2 | Never above 3/2 again; three short 3/2 cases on 17 Dec, all from opening PRs | Yes, extended by D21 (24 Dec): no PR while Review is full. Week 4: TODO 28 Dec |
| I-2 | Merge titles without the real PR number: 5 of 26 merges on 17 Dec | D15: title `HD-<n>: Merge pull request #<PR> – <title>` | 21 / 26 correct (81 %) | 20 / 20 (100 %, #77–#97); then 17 / 18 from 22 Dec (#105 slip, on my own card) | Replaced by I-3 |
| I-3 | The #105 slip showed hand-typed titles stay error-prone | D22: repo default merge message "Pull request title" – GitHub adds the PR number; squash / rebase turned off again | hand-typed, 1 slip in 18 | #132, #133, #134 … correct without typing; TODO 28 Dec: full count | Yes (working agreement v1.2) |

- Evidence: `docs/flow-metrics.md` (Bottlenecks and improvements, I-2 check method), `docs/evidence/2026-12-24-merge-settings.png`, meeting notes 10, 17, 24 Dec.
- TODO (Aleyna): lesson – a rule that people must remember (I-2) works for a while; a setting that removes the manual step (I-3) is more reliable.

## 4. Role-based status transitions

- Transition table: role × current status × target status (T1 – T16), `docs/transition-permissions-draft.md`, versions v0.3 → v0.6 after the client reviews.
- HTTP rules (SR-8): wrong role or no relation to the ticket → 403; transition not allowed in the current status → 409; allowed actor and transition but invalid input → 400; status unchanged in every case.
- My TDD cycles: **#1 HD-64** (SR-19: a technician who is not the assignee cannot start → 403), **#2 HD-75** (SR-16: resolution note 19 characters → 400, 20 → Resolved; paired with Sinem). Records: `docs/tdd/HD-64.md`, `docs/tdd/HD-75.md`.
- Endpoints for assign / start / resolve / reopen / priority (HD-121) and hold / resume (HD-134).
- Lesson: in my review of #119 I wrote that start already checked the assignee; HD-155 (Sinem) showed it did not (DEF-8). Since then I check the code before claiming a rule is implemented.
- TODO (Aleyna): one paragraph on why the table came first and the TDD cycles came from it.

## 5. Security

- Spring Security, HTTP Basic, stateless; roles Requester, Technician, IT Unit Manager as demo users (no campus SSO, synthetic data). Passwords only from environment variables; `.env.example` has placeholders; nothing secret in the repo.
- Two layers: coarse URL rules by role in the `SecurityFilterChain`, and the domain checks the relation to the ticket (owner, assignee).
- 401 keeps `WWW-Authenticate`; 403 has a fixed ProblemDetail body (HD-137).
- SR-3 / SR-4: a requester reads only own tickets – another requester gets 403 (by design not 404); technicians and managers read all (D33). Fail closed for an unknown user (HD-142; acceptance test HD-145).
- TODO (Aleyna): one paragraph on the risk we reduced (HD-101: unknown user must never pass).

## 6. Assignment

- SR-7: only the IT Unit Manager assigns, and only to a user with the Technician role (HD-163, DEF-7). Check order after Sinem's review: version (409) → status (409) → technician (400); the transaction rolls back, nothing is saved.
- SR-20: concurrent assignments – every request carries `version`, a stale one gets 409 (HD-121); since HD-139 every answer carries `version` too (DEF-5). Scenario 3 shows two managers with the same version: the second gets 409.
- DEF-9: a reassignment from On Hold ended the CR-2 pause only after HD-157's fix; HD-167 records the manager as `changedBy` of that entry (D32 amended).
- Known limitation: start and ordinary assignment write no history entry (no SR asks for it; D32 amended 24 Dec).
- TODO (Aleyna): one paragraph on the D32 correction – the agenda cited SR-13 wrongly; checking the SRS wording narrowed the card to the real defect.

## 7. AI use in my part

- Logged in `docs/ai-usage.md` with purpose and my checks.
- Used for: drafting documents and review comments, terminal commands, metric queries, and checking requirements against the code.
- In some of my TDD cards (HD-121, HD-134, HD-137, HD-142, HD-139, HD-163, HD-167) the assistant wrote the tests and the code; I ran every Red and Green, checked each output before committing and committed each step. My own TDD cycles are HD-64 and HD-75. From 24 Dec the assistant gives only templates with blanks for my cards.
- Mistakes found and corrected: a wrong NFR-5 method (corrected to the SRS method), the SR-13 reference behind D32, the #119 review claim, a wrong Spring 7 suggestion on #117.
- TODO (Aleyna): one or two sentences in my own words on what I learned about using an assistant.
