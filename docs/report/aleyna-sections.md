# Final report – Process, Kanban, flow metrics, improvements, transitions, security and assignment

**Author:** Aleyna Gültekin (process and Kanban owner; domain: role-based transitions, Spring Security, assignment) · **Card:** HD-170 · **Decision:** D36 (24 Dec 2026)

Every statement links to its evidence in the repository.

## 1. Process: Kanban board, WIP limits and policies

- Board (Jira, project HD): Backlog → Ready → In Progress → Review → Done. WIP limits: Ready 4, In Progress 3 (one per person), Review 2. Entry / exit rule per column. Evidence: `docs/kanban-policies.md`, `docs/working-agreement.md`.
- Work item = story, bug or technical task, ≤ 3 days; bigger cards are split. Blocked rule (flag + comment, meeting if > 1 day). WIP violation rule (reason as comment, reviewed weekly).
- Definition of Done (`docs/working-agreement.md`): acceptance criteria met, related tests pass, reviewed by another member, CI green, related docs updated, no open critical bug that blocks use – 6 items from 3 Dec; item 7 added on 24 Dec (D34: `verify` without `DEMO_*` before code / test / build PRs, after DEF-6).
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
| 4 | 22–27 Dec (measured 27 Dec) | 44 (without HD-1 – HD-6 and HD-60, closed on 26 – 27 Dec) | < 1 day (≈ 0–13 h per completion day) | 0 | 6 (open PRs 3/2 – 4/2 for minutes, all before D21) |

- Sources: JQL `status CHANGED TO Done DURING (…)`, Jira Cycle Time report, screenshots in `docs/evidence/`. Definitions in `docs/flow-metrics.md`.
- Weeks are calendar weeks (Monday – Sunday); the project started with the kick-off on 3 Dec, inside week 1. Cycle time = calendar time from entering In Progress to entering Done (`docs/kanban-policies.md`).
- Work item age (oldest unfinished card at the time of the weekly measurement, from the board – not at the end of the week): week 1 none, week 2 HD-72 (< 1 day, 11 Dec evening), week 3 HD-128 (21 Dec 20:10; Done the same evening), week 4 none open (27 Dec 12:33).
- Reading: throughput depends on card size – Week 1 was setup cards, Weeks 2–3 mixed TDD cards (1–2 days) with small document cards; so throughput is used as a range, not a fixed rate.
- Forecast (17 Dec): ≈ 40 card-sized items left; at 20–25 cards / week it fits with no buffer, at the TDD-card pace (8–12 / week) it takes 3–5 weeks. Update 21 Dec: ≈ 21 items, inflow ≈ outflow.
- What the forecast changed: CR-3 rejected (17 Dec, decided in the team chat); SR-17 / SR-18 deferred (CR-6), NFR-6 removed (CR-4), confirm transition cut, scope freeze from 24 Dec (D25–D29).

For us, the metrics were less a performance score than a tool that supported decisions about scope. Throughput rose from 21 to 28 and then to 48 cards per week, but this did not mean that we became three times more productive. Most cards finished in the first week were setup tasks completed in one day, while the third week mixed one- to two-day TDD cards with smaller documentation cards. We therefore read the throughput values as a range, not as an exact measure of speed.

The forecast of 17 Dec showed that about 40 card-sized items were left. This amount could fit into the remaining time only at our best throughput; at the pace of the TDD cards it could need three to five weeks. The forecast contributed to CR-3 being treated as the first candidate for a scope cut, and it was rejected the same day. Later, scope decisions were made on SR-17, SR-18, NFR-6 and the confirm transition, and from 24 Dec the scope was frozen. It should be noted, however, that these decisions were based not only on the throughput data but also on the project priorities and the time left.

The update of 21 Dec showed that about as many cards were added as were finished (48 created by 20:57 on 21 Dec – 49 with HD-134, created later that evening – and 48 finished in week 3). Cycle time mostly stayed under one day, and the WIP at the end of each week was between 0 and 1. The main reason was that we kept cards small and finished the current work before starting new work.

One important lesson from this experience is that coding cards and documentation cards should be measured separately from the start. This distinction would have helped us judge the completion times of different kinds of work more accurately and make more reliable forecasts in the future.


## 3. Process improvements with before / after

| # | Problem (metric) | Action | Before | After | Kept? |
|---|---|---|---|---|---|
| I-1 | Review bottleneck: Review 5/2 on 9 Dec | First 30 min of each day for reviews; no card into a full Review (D8, 10 Dec) | Review 5/2 | 5/2 did not happen again; short cases from opening PRs: three times 3/2 on 17 Dec, five periods of 2–12 min on 22 Dec (peak 4/2), one of 8 min on 24 Dec before D21 | Yes, extended by D21 (24 Dec): no PR while Review is full – no case after D21 (checked 27 Dec) |
| I-2 | Merge titles without the real PR number: 5 of 26 merges on 17 Dec | D15: title `HD-<n>: Merge pull request #<PR> – <title>` | 21 / 26 correct (81 %) | 20 / 20 (100 %, #77–#97); then 27 / 28 from 22 Dec until the setting (#105 slip, on my own card) | Replaced by I-3 |
| I-3 | The #105 slip showed hand-typed titles stay error-prone | D22: repo default merge message "Pull request title" – GitHub adds the PR number; squash / rebase turned off again | hand-typed: 27 / 28 correct (22 Dec – 24 Dec 13:57) | 18 / 18 correct (#129 – #146): 17 written by GitHub, #131 still typed by hand | Yes (working agreement v1.2) |

- Evidence: `docs/flow-metrics.md` (Bottlenecks and improvements, I-2 check method), `docs/evidence/2026-12-24-merge-settings.png`, meeting notes 10, 17, 24 Dec.

We treated each improvement as a small experiment: measure the problem, change one rule, measure again. **I-1** came from the board itself: on 9 Dec Review held five cards against a limit of two, so finished work waited and nobody pulled new work. The review slot (first 30 minutes of the day for reviews, no card into a full Review) removed the big pile-up – 5/2 never happened again. But short violations from opening PRs remained – three on 17 Dec, five on 22 Dec with a peak of 4/2 (some of them on my own cards) and one on 24 Dec, less than an hour before the meeting – which showed a gap: the rule covered moving cards, not opening PRs. So on 24 Dec we extended it to "no new PR while Review is full" (D21), and the open-PR check on 27 Dec found no violation after D21.

**I-2 and I-3** taught us something different. Merge titles without the real PR number broke the link between a card and its merge. A written rule (D15) raised the share of correct titles from 81 % to 100 % – but on 22 Dec I broke it myself on my own card (#105), as the process owner. A rule that people must remember works only while everyone remembers it. So instead of a stricter rule we removed the manual step: since 24 Dec GitHub writes the merge title from the PR title and adds the number itself (D22), and every merge since then has been correct – 17 titles written by GitHub, one (#131) still typed by hand.

The lesson for us: an improvement needs a number before and after, and the most reliable fix is one that does not depend on people remembering it.


## 4. Role-based status transitions

Before writing the transition code, I prepared a rule table that shows, for each role, whether a change from the current status to a target status is allowed. After the reviews by the team and the client role-player, the table went through four versions, v0.3 – v0.6. It then became a shared reference for the SRS (SR-8, SR-16, SR-19), the state diagram and the tests. Each rule in the table could be turned directly into a test case, and the table was the basis of my first TDD work. For example, HD-64 checked the rule that a technician who is not the assignee cannot resolve a ticket (403). HD-75, which I did in a pair with Sinem, tested the limit of the resolution note: a 19-character note was rejected and a 20-character note was accepted. The table also helped us agree early on the error codes: 403 for a wrong role, 409 for a wrong status and 400 for invalid input. Another important rule was that a rejected request does not change the ticket's status. The transition endpoints came with HD-121 and HD-134. Still open is one parameterised test over every cell of the decision table (NFR-2 ⏳), so SR-8 stays 🟡.

A review mistake I made in this process also became an important lesson. In my review of #119 I wrote, without checking the code, that starting a ticket already checked the assignee. Sinem's work in HD-155 showed that this was not true (DEF-8). After this experience I started to check the code itself before saying that a rule is implemented, instead of relying only on the design table or my memory.


## 5. Security

Security in our project has two layers. Spring Security answers the first question – who is calling and which role do they have – with HTTP Basic on stateless requests and three demo users, one per role (there is no campus SSO, and all data is synthetic). The domain answers the second question – does this user have the right relation to this ticket – for example whether a requester owns it or a technician is its assignee. We kept the coarse role rules in the security configuration and the relation rules in the domain, so each check lives where its information is. Passwords come only from environment variables and are stored as bcrypt hashes; the repository holds placeholders in `.env.example` and nothing secret. Two rules were important to us. First, fail closed: a user the system does not know can never create or read a ticket (HD-101, HD-142). Second, clear answers: 401 when the login is missing or wrong, and 403 with the same ProblemDetail body when the user is known but not allowed (HD-137). For SR-3 and SR-4, a requester reads only their own tickets and another requester gets 403 – a deliberate choice over 404, recorded in SR-4 – while technicians and managers can read every ticket (D33). Testing over real HTTP mattered here: in her review of HD-93 Esra found that CSRF protection blocked our HTTP Basic POST requests, which the unit tests had not shown, so CSRF is now off only for the stateless `/api/**` endpoints.


## 6. Assignment

Assignment is where the most rules meet. SR-7 allows only the IT Unit Manager to assign, and only to a user with the Technician role. Until HD-163 any user id was accepted (DEF-7, found in a review). HD-163 added the technician check, and Sinem's review of it improved the order of the checks: SR-8 gives 409 when the transition is invalid for the status "even if the user has the required role", so a stale version (409) and a wrong status (409) are now rejected before a non-technician (400), and the transaction rolls back so nothing is saved. Concurrent assignment (SR-20) is handled with versions: every request carries the version the client last saw and a stale one gets 409 (HD-121), and since HD-139 every answer carries the new version, so a client never has to guess it. Acceptance scenario 3 shows two managers sending the same version one after the other – the second gets 409; a real race between two updates is caught by `@Version` in the database (HD-111). While reviewing the CR-2 pair work (HD-157) I found that a ticket reassigned while On Hold kept its pause open and could never become overdue; it was fixed before the merge and logged as DEF-9, and HD-167 later recorded the manager who reassigned. HD-167 also taught me to read the requirement before planning the work: the meeting agenda had said that start and assign must write history entries "because of SR-13", but SR-13 is only about reopens and no requirement asks for that history. Under the scope freeze the team narrowed the card to the real defect (D32 amended), and history for start and ordinary assignment is a known limitation.


## 7. AI use in my part

I used an AI assistant throughout the project and logged each use in `docs/ai-usage.md` with its purpose and what I checked or changed. In the first two weeks I wrote my TDD tests and code myself and used the assistant to review them: I wrote the tests and the code of HD-64, HD-69, HD-70, HD-75 (paired with Sinem) and HD-76 myself. In HD-77, HD-93, HD-94, HD-101, HD-102, HD-111 and HD-120 I filled in the test values and expected results from templates, while most of the Green code came from the assistant. In the last week, under time pressure, the assistant wrote the tests and the code for HD-121, HD-134, HD-137, HD-142, HD-145, HD-139, HD-163 and HD-167; I ran every Red and Green myself, checked each output before committing and handled the review points. On 24 Dec I noticed that this did not match the rule that we write our TDD commits ourselves, so from then on I went back to templates with blanks for my cards. The assistant was useful for checking the code against our requirements and for finding gaps, but it also made mistakes that I had to catch: a wrong NFR-5 method (corrected after I showed the SRS text), the SR-13 reference behind D32, a review claim on #119 that I took from the assistant without checking the code and a wrong Spring 7 suggestion on #117. My lesson is that an assistant speeds up the work only if I keep checking it against the requirements and the code, and that I learn the most when I write the test myself.


## 8. Top risks at the end of the project

The risk register (`docs/risks.md`, R1 – R13) was reviewed on 3, 19 and 26 Dec. The highest risks and what happened to them:

| Risk | Score | What happened | Status (27 Dec) |
|---|---|---|---|
| R2 – not enough time, scope grows | 9 | Happened: the forecast showed the full list would not fit. Managed by cutting CR-3, SR-17 / SR-18, NFR-6 and the confirm transition, and by a scope freeze from 24 Dec (D25 – D29) | Mitigated (scope cut) |
| R1 – TDD Red commits get lost | 6 | Squash and rebase merging were found enabled again on 24 Dec and turned off; no squash or rebase merge reached `main` | Mitigated |
| R3 – cards pile up in Review | 6 | Happened on 9 Dec (5/2), briefly on 17 Dec (3/2), on 22 Dec (up to 4/2, from open PRs) and on 24 Dec (8 min, before D21); handled by I-1 and its extension D21 | Mitigated – no case after D21 (checked 27 Dec) |
| R7 – one member's individual evidence stays weak | 3 | Partly happened for me: several of my last-week TDD cards were written by the AI assistant (section 7); recorded honestly, templates only since 24 Dec | Occurred – recorded |
| R13 – the instructor cannot open the repository or the board | 6 | New on 26 Dec. The repository is public (checked 27 Dec); Jira is covered by the CSV export of all 153 cards and the board and report screenshots in `docs/evidence/` | Mitigated |

The lesson: a risk register is useful only if it is reviewed when the project changes. R2 and R3 were caught early because the flow metrics showed them, while R1 came back silently through a repository setting and was found only by checking it.
