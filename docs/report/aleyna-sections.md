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
We chose Kanban because it was the method allowed for a three-person team, and because it has no fixed sprints: during a busy term at university we did not have to commit to a sprint goal, and the work could flow at the pace we actually had. The WIP limits made us plan together and finish work one item at a time instead of starting many things at once. Sometimes we had to wait – for example when Review was full on 9 Dec (5/2) – but we used that time to help each other with reviews. We would choose Kanban again and keep the WIP limits, because they kept the number of unfinished items very low (WIP was 0–1 at the end of every week, see section 2).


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
For us, the metrics were less a performance score than a tool that supported decisions about scope. Throughput rose from 21 to 28 and then to 48 cards per week, but this did not mean that we became three times more productive. Most cards finished in the first week were setup tasks completed in one day, while the third week mixed one- to two-day TDD cards with smaller documentation cards. We therefore read the throughput values as a range, not as an exact measure of speed.

The forecast of 17 Dec showed that about 40 card-sized items were left. This amount could fit into the remaining time only at our best throughput; at the pace of the TDD cards it could need three to five weeks. The forecast contributed to CR-3 being treated as the first candidate for a scope cut, and it was rejected the same day. Later, scope decisions were made on SR-17, SR-18, NFR-6 and the confirm transition, and from 24 Dec the scope was frozen. It should be noted, however, that these decisions were based not only on the throughput data but also on the project priorities and the time left.

The update of 21 Dec showed that the numbers of finished and newly added cards were equal. Cycle time mostly stayed under one day, and the WIP at the end of each week was between 0 and 1. The main reason was that we kept cards small and finished the current work before starting new work.

One important lesson from this experience is that coding cards and documentation cards should be measured separately from the start. This distinction would have helped us judge the completion times of different kinds of work more accurately and make more reliable forecasts in the future.


## 3. Process improvements with before / after

| # | Problem (metric) | Action | Before | After | Kept? |
|---|---|---|---|---|---|
| I-1 | Review bottleneck: Review 5/2 on 9 Dec | First 30 min of each day for reviews; no card into a full Review (D8, 10 Dec) | Review 5/2 | Never above 3/2 again; three short 3/2 cases on 17 Dec, all from opening PRs | Yes, extended by D21 (24 Dec): no PR while Review is full. Week 4: TODO 28 Dec |
| I-2 | Merge titles without the real PR number: 5 of 26 merges on 17 Dec | D15: title `HD-<n>: Merge pull request #<PR> – <title>` | 21 / 26 correct (81 %) | 20 / 20 (100 %, #77–#97); then 17 / 18 from 22 Dec (#105 slip, on my own card) | Replaced by I-3 |
| I-3 | The #105 slip showed hand-typed titles stay error-prone | D22: repo default merge message "Pull request title" – GitHub adds the PR number; squash / rebase turned off again | hand-typed, 1 slip in 18 | #132, #133, #134 … correct without typing; TODO 28 Dec: full count | Yes (working agreement v1.2) |

- Evidence: `docs/flow-metrics.md` (Bottlenecks and improvements, I-2 check method), `docs/evidence/2026-12-24-merge-settings.png`, meeting notes 10, 17, 24 Dec.
We treated each improvement as a small experiment: measure the problem, change one rule, measure again. **I-1** came from the board itself: on 9 Dec Review held five cards against a limit of two, so finished work waited and nobody pulled new work. The review slot (first 30 minutes of the day for reviews, no card into a full Review) removed the pile-up – Review never went above 3/2 again. But the three short violations on 17 Dec showed a gap: they came from opening PRs, not from moving cards, so on 24 Dec we extended the rule to "no new PR while Review is full" (D21).

**I-2 and I-3** taught us something different. Merge titles without the real PR number broke the link between a card and its merge. A written rule (D15) raised the share of correct titles from 81 % to 100 % – but on 22 Dec I broke it myself on my own card (#105), as the process owner. A rule that people must remember works only while everyone remembers it. So instead of a stricter rule we removed the manual step: since 24 Dec GitHub writes the merge title from the PR title and adds the number itself (D22), and every merge since then has been correct without anyone typing it.

The lesson for us: an improvement needs a number before and after, and the most reliable fix is one that does not depend on people remembering it.


## 4. Role-based status transitions

- Transition table: role × current status × target status (T1 – T16), `docs/transition-permissions-draft.md`, versions v0.3 → v0.6 after the client reviews.
- HTTP rules (SR-8): wrong role or no relation to the ticket → 403; transition not allowed in the current status → 409; allowed actor and transition but invalid input → 400; status unchanged in every case.
- My TDD cycles: **#1 HD-64** (SR-19, row T7: a technician who is not the assignee cannot resolve → 403), **#2 HD-75** (SR-16: resolution note 19 characters → 400, 20 → Resolved; paired with Sinem). Records: `docs/tdd/HD-64.md`, `docs/tdd/HD-75.md`.
- Endpoints for assign / start / resolve / reopen / priority (HD-121) and hold / resume (HD-134).
- Lesson: in my review of #119 I wrote that start already checked the assignee; HD-155 (Sinem) showed it did not (DEF-8). Since then I check the code before claiming a rule is implemented.
Before writing the transition code, I prepared a rule table that shows, for each role, whether a change from the current status to a target status is allowed. After the reviews by the team and the client role-player, the table went through four versions, v0.3 – v0.6. It then became a shared reference for the SRS (SR-8, SR-16, SR-19), the state diagram and the tests. Each rule in the table could be turned directly into a test case, and the table was the basis of my first TDD work. For example, HD-64 checked the rule that a technician who is not the assignee cannot resolve a ticket (403). HD-75, which I did in a pair with Sinem, tested the limit of the resolution note: a 19-character note was rejected and a 20-character note was accepted. The table also helped us agree early on the error codes: 403 for a wrong role, 409 for a wrong status and 400 for invalid input. Another important rule was that a rejected request does not change the ticket's status.

A review mistake I made in this process also became an important lesson. In my review of #119 I wrote, without checking the code, that starting a ticket already checked the assignee. Sinem's work in HD-155 showed that this was not true (DEF-8). After this experience I started to check the code itself before saying that a rule is implemented, instead of relying only on the design table or my memory.


## 5. Security

- Spring Security, HTTP Basic, stateless; roles Requester, Technician, IT Unit Manager as demo users (no campus SSO, synthetic data). Passwords only from environment variables; `.env.example` has placeholders; nothing secret in the repo.
- Two layers: coarse URL rules by role in the `SecurityFilterChain`, and the domain checks the relation to the ticket (owner, assignee).
- 401 keeps `WWW-Authenticate`; 403 has a fixed ProblemDetail body (HD-137).
- SR-3 / SR-4: a requester reads only own tickets – another requester gets 403 (by design not 404); technicians and managers read all (D33). Fail closed for an unknown user (HD-142; acceptance test HD-145).
Security in our project has two layers. Spring Security answers the first question – who is calling and which role do they have – with HTTP Basic on stateless requests and three demo users, one per role (there is no campus SSO, and all data is synthetic). The domain answers the second question – does this user have the right relation to this ticket – for example whether a requester owns it or a technician is its assignee. We kept the coarse role rules in the security configuration and the relation rules in the domain, so each check lives where its information is. Passwords come only from environment variables and are stored as bcrypt hashes; the repository holds placeholders in `.env.example` and nothing secret. Two rules were important to us. First, fail closed: a user the system does not know can never create or read a ticket (HD-101, HD-142). Second, clear answers: 401 when the login is missing or wrong, and 403 with the same ProblemDetail body when the user is known but not allowed (HD-137). For SR-3 and SR-4, a requester reads only their own tickets and another requester gets 403 – a deliberate choice over 404, recorded in SR-4 – while technicians and managers can read every ticket (D33). Testing over real HTTP mattered here: in her review of HD-93 Esra found that CSRF protection blocked our HTTP Basic POST requests, which the unit tests had not shown, so CSRF is now off only for the stateless `/api/**` endpoints.


## 6. Assignment

- SR-7: only the IT Unit Manager assigns, and only to a user with the Technician role (HD-163, DEF-7). Check order after Sinem's review: version (409) → status (409) → technician (400); the transaction rolls back, nothing is saved.
- SR-20: concurrent assignments – every request carries `version`, a stale one gets 409 (HD-121); since HD-139 every answer carries `version` too (DEF-5). Scenario 3 shows two managers with the same version: the second gets 409.
- DEF-9: a reassignment from On Hold ended the CR-2 pause only after HD-157's fix; HD-167 records the manager as `changedBy` of that entry (D32 amended).
- Known limitation: start and ordinary assignment write no history entry (no SR asks for it; D32 amended 24 Dec).
Assignment is where the most rules meet. SR-7 allows only the IT Unit Manager to assign, and only to a user with the Technician role. Until HD-163 any user id was accepted (DEF-7, found in a review). HD-163 added the technician check, and Sinem's review of it improved the order of the checks: SR-8 gives 409 when the transition is invalid for the status "even if the user has the required role", so a stale version (409) and a wrong status (409) are now rejected before a non-technician (400), and the transaction rolls back so nothing is saved. Concurrent assignment (SR-20) is handled with versions: every request carries the version the client last saw and a stale one gets 409 (HD-121), and since HD-139 every answer carries the new version, so a client never has to guess it. Acceptance scenario 3 shows two managers sending the same version one after the other – the second gets 409; a real race between two updates is caught by `@Version` in the database (HD-111). While reviewing the CR-2 pair work (HD-157) I found that a ticket reassigned while On Hold kept its pause open and could never become overdue; it was fixed before the merge and logged as DEF-9, and HD-167 later recorded the manager who reassigned. HD-167 also taught me to read the requirement before planning the work: the meeting agenda had said that start and assign must write history entries "because of SR-13", but SR-13 is only about reopens and no requirement asks for that history. Under the scope freeze the team narrowed the card to the real defect (D32 amended), and history for start and ordinary assignment is a known limitation.


## 7. AI use in my part

I used an AI assistant throughout the project and logged each use in `docs/ai-usage.md` with its purpose and what I checked or changed. In the first two weeks I wrote my TDD tests and code myself and used the assistant to review them: I wrote the tests and the code of HD-64, HD-69, HD-70, HD-75 (paired with Sinem) and HD-76 myself. In HD-77, HD-93, HD-94, HD-101, HD-102, HD-111 and HD-120 I filled in the test values and expected results from templates, while most of the Green code came from the assistant. In the last week, under time pressure, the assistant wrote the tests and the code for HD-121, HD-134, HD-137, HD-142, HD-145, HD-139, HD-163 and HD-167; I ran every Red and Green myself, checked each output before committing and handled the review points. On 24 Dec I noticed that this did not match the rule that we write our TDD commits ourselves, so from then on I went back to templates with blanks for my cards. The assistant was useful for checking the code against our requirements and for finding gaps, but it also made mistakes that I had to catch: a wrong NFR-5 method (corrected after I showed the SRS text), the SR-13 reference behind D32, a wrong review claim on #119 and a wrong Spring 7 suggestion on #117. My lesson is that an assistant speeds up the work only if I keep checking it against the requirements and the code, and that I learn the most when I write the test myself.


## 8. Top risks at the end of the project

The risk register (`docs/risks.md`, R1 – R13) was reviewed on 3, 19 and 26 Dec. The highest risks and what happened to them:

| Risk | Score | What happened | Status (26 Dec) |
|---|---|---|---|
| R2 – not enough time, scope grows | 9 | Happened: the forecast showed the full list would not fit. Managed by cutting CR-3, SR-17 / SR-18, NFR-6 and the confirm transition, and by a scope freeze from 24 Dec (D25 – D29) | Mitigated (scope cut) |
| R1 – TDD Red commits get lost | 6 | Squash and rebase merging were found enabled again on 24 Dec and turned off; no squash or rebase merge reached `main` | Mitigated |
| R3 – cards pile up in Review | 6 | Happened on 9 Dec (5/2) and briefly on 17 Dec (3/2); handled by I-1 and its extension D21 | Open (Week 4 on 28 Dec) |
| R7 – one member's individual evidence stays weak | 3 | Partly happened for me: several of my last-week TDD cards were written by the AI assistant (section 7); recorded honestly, templates only since 24 Dec | Occurred – recorded |
| R13 – the instructor cannot open the repository or the board | 6 | New on 26 Dec; access is granted and checked on 28 Dec, with a Jira export as a backup | Open |

The lesson: a risk register is useful only if it is reviewed when the project changes. R2 and R3 were caught early because the flow metrics showed them, while R1 came back silently through a repository setting and was found only by checking it.
