# Flow Metrics – Group 9 IT Help Desk

> Owner: Aleyna Gültekin. Updated weekly before the Thursday team meeting (see docs/working-agreement.md).
> Sources: Jira Cumulative Flow Diagram (WIP), Control Chart (cycle time), board (item age).

## Definitions

- **WIP:** cards in In Progress + Review, sampled once per day.
- **Throughput:** cards that entered Done during the week.
- **Cycle time:** calendar days from entering In Progress to entering Done.
- **Work item age:** for unfinished cards, calendar days since entering In Progress.

## Daily WIP

| Date | In Progress | Review | WIP total | Blocked cards | Note |
|---|---|---|---|---|---|
| 2026-12-03 | 0 | 0 | 0 | 0 | See WIP violations below for the 20/3 CSV violation during the day. |
| 2026-12-11 | 1 | 0 | 1 | 0 | End of day: only HD-72 in progress; board screenshot docs/evidence/2026-12-12-board.png (taken 12 Dec, 00:08). |
| 2026-12-21 | 1 | 0 | 1 | 0 | 20:10: only HD-128 in progress (Done later that evening); HD-121 entered Review after the snapshot. Board screenshot docs/evidence/2026-12-21-board.png. |

## Weekly summary

| Week | Dates | Throughput | Avg cycle time (days) | Max cycle time (days) | Avg WIP | Oldest open item (ID, age) | WIP violations |
|---|---|---|---|---|---|---|---|
| 1 | 2026-12-01 – 2026-12-07 | 21 | 0 (Jira: 49.97 min) | < 1 | 0 (end of day) | – | 1 |
| 2 | 2026-12-08 – 2026-12-14 | 28 | < 1 (Jira: about 2–14 h) | < 1 | 1 (end of 11 Dec) | HD-72, < 1 day | 1 |
| 3 | 2026-12-15 – 2026-12-21 | 48 | mostly < 1 (Jira: ≈ 0.5–37 h per completion day, peak ≈ 37 h) | ≈ 1.5 (highest daily average, ≈ 37 h) | 1 (end of 21 Dec) | HD-128 (Esra), the only open card at 20:10; Done the same evening | 3 (see WIP violations) |
| 4 | 2026-12-22 – 2026-12-27 (measured 27 Dec, 12:33) | 44 (47 incl. HD-3, HD-4, HD-60 – see Week 4 source) | < 1 (Jira: ≈ 0–13 h per completion day) | ≈ 0.5 (highest daily average ≈ 13 h) | 0 (27 Dec: Ready 0, In Progress 0, Review 0) | – (no open card on 27 Dec) | 6 (open PRs over the Review limit, all before D21 – see WIP violations) |
| 5 | | | | | | | |
| 6 | | | | | | | |

## Cycle time per card

| Card | Type | Entered In Progress | Entered Done | Cycle time (days) |
|---|---|---|---|---|
| HD-7 … HD-22, HD-45, HD-51–54 (21 cards) | Task (HD-52: Task) | 2026-12-03 | 2026-12-03 | 0 |

**Cycle Time Source:** The average cycle time is based on Jira's *Reports → Cycle Time* chart, specifically the data point for December 3. All 21 Week 1 cards were both created and moved to Done on December 3, confirming that they were completed on the same day. Jira reports an average cycle time of 49.97 minutes, which is less than one day and is therefore represented as 0 days in the table. HD-7 and HD-8 are included in Jira's reported average; they are excluded only from calculations based on commit timestamps.

**Week 2 source (as of 11 Dec):** Throughput is the JQL `project = HD AND status CHANGED TO Done DURING ("2026-12-08", "2026-12-11 23:59")` = 27 cards; Jira's report overview also shows 27 completed in the last 7 days. Cycle time comes from Jira's *Reports → Cycle time* chart, which shows averages per creation day in hours: between about 2 and 14 hours for every group, so less than one day. WIP and the oldest item come from the board (Backlog 9, Ready 0, In Progress 1, Review 0, Done 48). Screenshots were taken on 12 Dec between 00:02 and 00:08: `docs/evidence/2026-12-12-board.png`, `-cfd.png`, `-cycle-time.png`, `-reports-overview.png`. The week ends on 14 Dec; if more cards reach Done before then, this row is updated. **Final (checked 17 Dec):** the same JQL up to `2026-12-14 23:59` gives **28** cards – HD-72 reached Done on 12 Dec; the other columns are unchanged. Screenshot `docs/evidence/2026-12-17-week2-done-final.png`.

**Week 3 source (21 Dec):** Throughput is the JQL `project = HD AND status CHANGED TO Done DURING ("2026-12-15", "2026-12-21 23:59")` = **48** cards, final value checked on 22 Dec at 09:03 (Esra 18, Sinem 17, Aleyna 13); at 20:56 on 21 Dec it was 44, and HD-121, HD-129, HD-131 and HD-133 reached Done later that evening. Jira's report overview at 20:57 showed 44 completed and 48 created in the last 7 days (106 cards in total). Screenshot of the final JQL: `docs/evidence/2026-12-22-week3-done-final.png`. Cycle time comes from *Reports → Cycle time* (average per completion day, in hours): nine points between ≈ 0.5 and ≈ 37 h, one peak at ≈ 37 h, the last points ≤ 4 h. The dates on the x axis are cut off in Jira, so the peak cannot be tied to a day from the chart alone. HD-101 went from Backlog straight to Review, so its cycle time cannot be measured (meeting notes 17 Dec). WIP and the oldest item come from the board at 20:10 (Backlog 8, Ready 0, In Progress 1, Review 0, Done 71). Screenshots: `docs/evidence/2026-12-21-board.png`, `-reports-overview.png`, `-cycle-time.png`.

**Week 4 source (27 Dec):** Throughput is the JQL `project = HD AND status CHANGED TO Done DURING ("2026-12-22", "2026-12-27 23:59") AND key not in (HD-1, HD-2, HD-3, HD-4, HD-5, HD-6, HD-60)` = **44** cards, checked on 27 Dec at 12:33 (without the filter: 47). Excluded: HD-1 – HD-6, the capability umbrella cards (C1 – C6), closed on 26 – 27 Dec after their child cards with a comment that lists them, and HD-60, a duplicate of HD-96 (#59); none of them was work done in Week 4. HD-172, an empty card created by mistake, was deleted. Week 4 is measured on 27 Dec because the team finished before the 29 Dec submission; a card finished on 28 Dec is not in this count. Cycle time comes from Jira's Reports → cycle time by completion date. Flow balance from the reports overview: 53 cards completed and 50 created in the last 7 days (21 – 27 Dec, including the closed umbrella cards), so inflow and outflow stayed about equal. Evidence: `docs/evidence/2026-12-27-week4-done-jql-filtered.png`, `-unfiltered.png`, `2026-12-27-cycle-time.png`, `2026-12-27-reports-overview.png`, `2026-12-27-board.png`.

## WIP violations

| Date | Column | Count / limit | Card | Reason | Discussed in meeting |
|---|---|---|---|---|---|
| 2026-12-03 | In Progress | 20 / 3 | HD-23 … HD-44 | Tooling error, not real work: the backlog CSV was imported twice and the duplicate set landed in In Progress. Duplicates were deleted the same day; HD-1 … HD-22 kept. | Next team meeting (Thu) |
| 2026-12-09 | Review | 5 / 2 | HD-62, HD-63, HD-66, HD-68, HD-69 | HD-62 and HD-63 were already waiting for review in the evening while one reviewer (Sinem) was unavailable; HD-66 (~23:00), HD-68 (23:46) and HD-69 (~23:49) were moved in on top, as the Jira comments on these cards say. HD-69 was moved in before merging so its history shows Review. Back within the limit on 10 Dec (HD-63, HD-69 merged that night, HD-62 on 10 Dec). | Thursday 10 Dec (agenda: Review bottleneck) |
| 2026-12-17 | Review (open PRs) | 3 / 2 | HD-95 (#58), HD-93 (#60), HD-98 (#62) | Three PRs were open at the same time from 16:05:55 to 16:07:19 (≈ 1.5 min), from `gh pr view <n> --json createdAt,mergedAt`; the Jira column can differ by a few minutes. Found by Esra in the HD-133 review (#100). | Team meeting 24 Dec |
| 2026-12-17 | Review (open PRs) | 3 / 2 | HD-103 (#66), HD-104 (#67), HD-94 (#68) | Open at the same time from 16:43:51 to 16:49:39 (≈ 6 min), same source. | Team meeting 24 Dec |
| 2026-12-17 | Review | 3 / 2 | HD-103, HD-106, HD-108 | At about 23:30 HD-106 (#72) was moved to Review while HD-103 (#66) and HD-108 (#73) were still waiting for review fixes; Esra wrote the reason on HD-106. Back within the limit after HD-103 was approved and merged (23:36). | Team meeting 17 Dec (docs/meetings/2026-12-17-team.md) |
| 2026-12-22 | Review (open PRs) | 3 / 2 – 4 / 2 | #104 – #117 | Five short periods between 09:35 and 10:55 (≈ 3, 6, 7, 12 and 2 min); peak 4/2 from 10:33 to 10:44 (#113 – #116). Many small PRs were opened and merged one after another that morning, four of them on my cards (#106, #109, #112, #113). Counted from the GitHub API created / closed times (same method as on 17 Dec); the Jira column can differ by minutes. | Found on 27 Dec, after D21 |
| 2026-12-24 | Review (open PRs) | 3 / 2 | #124, #125, #126 | 12:44 – 12:53 (≈ 8 min), before the meeting that decided D21 (it started ≈ 13:25). No period over the limit after D21 (checked 27 Dec). | Found on 27 Dec |

## Bottlenecks and improvements

| # | Observed problem (with metric) | Action | Started | Before | After | Kept? |
|---|---|---|---|---|---|---|
| I-1 | Review bottleneck: Review 5/2 on 9 Dec (WIP violation) | First 30 minutes of each working day for reviews; no card moves to Review while it is full (D8) | 2026-12-10 | Review 5/2 (9 Dec) | Review 0 at the end of 11 Dec. Week 3: over the limit three times on 17 Dec, each for minutes and never 5/2 again (3/2 at 16:05–16:07 and 16:43–16:49 counted from open PRs, 3/2 at ≈ 23:30–23:36 on the board); Review 0 at the end of 21 Dec. Gap: the rule was applied to moving cards, not to opening a PR. Week 4 (checked 27 Dec): six short periods over the limit from open PRs – five on 22 Dec, 09:35 – 10:55, peak 4/2, and one on 24 Dec, 12:44 – 12:53 – all before D21; none after D21 | Yes, extended by D21 (24 Dec): no PR is opened while Review is full; no violation after D21 (27 Dec) |
| I-2 | Merge titles without the real PR number: on 17 Dec 5 of 26 PR merges (#55 `#NN`, #60 no number, #61 says `#60`, #64 `#…`, #73 `#<no>`; two of them on the process owner's cards, HD-93 and HD-77) | D15: merge title `HD-<n>: Merge pull request #<PR> – <title>` with the real PR number | 2026-12-18 (meeting 17 Dec 23:53–00:02) | 21 / 26 correct (81 %, #51–#76) | 20 / 20 correct (100 %, #77–#97); 22 Dec – 24 Dec 13:57 (before the setting): 27 / 28 – #105 kept a placeholder | Replaced by I-3 (D22, 24 Dec) |
| I-3 | Hand-typed merge titles stay error-prone: #105 on 22 Dec, on the process owner's card | D22: repo default merge message "Pull request title" – GitHub writes the title and adds the PR number; squash and rebase merging turned off again | 2026-12-24 (13:57) | 27 / 28 titles correct before the setting (22 Dec – 24 Dec 13:57, all typed by hand) | 18 / 18 correct after the setting (#129 – #146, 24 – 27 Dec): 17 written by GitHub, #131 still typed by hand | Yes (working agreement v1.2) |

**I-2 check (21 Dec):** every PR from `gh pr list --state merged --search "merged:>=2026-12-17" --json number,mergeCommit` was compared with the subject of its merge commit (`git log -1 --format=%s <sha>`); a title counts as correct only if it contains `#` and its own PR number.


**I-2 / I-3 check (27 Dec):** the machine used had no `gh`, so the merge-commit subjects were listed with `git log origin/main --first-parent`. 22 Dec – 24 Dec 11:20 had already been checked with `gh` on 24 Dec (17 / 18, #105). The 11 hand-typed titles after that (#119 – #128, #131) were compared one by one with the PR titles on GitHub (11 / 11, screenshots `docs/evidence/2026-12-27-merged-prs-1.png` – `-3.png`); of the 18 titles from #129 on, 17 were written by GitHub and #131 was typed by hand. Week 4 in total: 45 / 46 correct.

## Remaining-scope forecast (draft 17 Dec, updated 21 Dec)

### Throughput so far

| Week | Throughput | Note |
|---|---|---|
| 1 | 21 | almost only setup and document cards, all done on 3 Dec |
| 2 | 28 | incl. HD-72 (Done 12 Dec) |
| 3 (partial) | 17 by 17 Dec, 18:06 | HD-76, HD-77, HD-86, HD-87, HD-88, HD-89, HD-90, HD-91, HD-92, HD-93, HD-94, HD-95, HD-96, HD-97, HD-98, HD-99, HD-100 (JQL `project = HD AND status CHANGED TO Done DURING ("2026-12-15", "2026-12-17 18:06")`, checked in the issue search without board filters: 17/17; screenshot docs/evidence/2026-12-17-week3-done-jql.png). HD-104 was merged at 16:49 but its card was still in Review at 18:06, so it is not counted yet. Mostly small cards (CI, docs, traceability) next to 5 TDD cards |
| 3 (final) | 48 | 15–21 Dec, JQL checked on 22 Dec (44 at 20:56 on 21 Dec); persistence, Ticket API, CR-1 escalation, auto-close, dashboard service next to small document cards |

Average of the full weeks (Weeks 1–2, as of 17 Dec): **24.5 cards / week**. A card is not a fixed size: Week 1 was setup, Weeks 2–3 mix TDD cards (1–2 days) with small process cards (AI log, meeting note). Throughput is therefore used as a range.

### Why the backlog count is not enough

The backlog on 17 Dec has 10 cards, but HD-1 … HD-6 are capabilities (C1–C6), each several days of work. The remaining work is therefore listed as card-sized items (≤ 3 days, working agreement), taken from the project plan (Weeks 3–4b). HD-94 and HD-101 (both Done, 17 Dec) are no longer counted.

| Area | Items (one card each) | Count |
|---|---|---|
| Persistence + API | ticket persistence (Flyway, JPA, repository); transition endpoints assign / start / resolve; reopen endpoint; cancel; manager sets priority (SR-5, SR-6); exception → ProblemDetail mapping (D1) | 7 |
| Domain follow-ups | ticket history (HD-102, SR-13); reopen in Ticket (HD-105, Sinem); response deadline met (HD-106, PR #72, Esra); auto-close (T10); resolution deadline; new resolution deadline after reopen (SR-25); start / hold / resume by another technician (SR-19) | 7 |
| Dashboard / NFR | overdue query, dashboard endpoint (C6), first NFR measurements (README for the demo users is done: HD-100) | 3 |
| Change requests | CR-1 escalation in 2 cards (SR-21 – SR-24: High/Critical after the deadline and once per deadline type; not in On Hold / terminal states, history entry and flag), CR-2 On Hold pause (TDD #9), CR-3 technician limit (TDD #8) + concurrency test + dashboard 4/5, traceability / change log / diagrams after CRs | 6 |
| Release & quality | v0.2 tag, Docker image + test deploy, deployment + rollback rehearsal, red pipeline evidence, 3 acceptance scenarios automated, fault injection, usability test (NFR-3), independent install test | 8 |
| Process & documents | process improvement 1 and 2 (before/after), defect analysis, evidence index, client feedback, final report, quick-start guide, v1.0 tag, demo rehearsal, interim status (if the instructor asks for one) | 9 |
| **Total** | | **≈ 40** |

### Forecast

- Time left: the final deadline is **29 Dec** (moved forward from the plan's 30 Dec / 1 Jan). From 18 Dec that is **12 days, about 1.7 weeks**.
- At **20–25 cards per week** (our average), ≈ 40 cards take **1.6 – 2.0 weeks** → fits only at about 24 cards per week or more, **no buffer**.
- The items above are larger on average than the Week 1–2 cards (endpoints, integration tests, CRs). At the pace of our TDD cards (**≈ 8–12 per week**), the same work takes **3.3 – 5.0 weeks** – about two to three times the time we have.

**Reading:** the real value is between these two, so the full list does not fit safely. Persistence and the endpoints must start in Week 3, the dashboard stays a "Should" (risk register: "scope overflows"), and the team should decide which items to cut or shrink. The forecast is checked every Thursday with the new throughput.

### Open points (team meeting 17 Dec)

1. Who takes ticket persistence (blocks the endpoints and most integration tests)?
2. Is the item list complete?
3. Measure code cards and process cards separately from Week 4 on?
4. What do we cut if the pace stays near the TDD-card rate? Candidates: CR-3 (team proposal, not yet in the change log – CR-1 and CR-2 already meet the "at least 2 changes" rule), dashboard details, the optional prototype evaluation.
5. Is there an interim report? `docs/change-log.md` says there is none (17 Dec); confirm and remove the "interim" wording from the plan cards.

### Update 21 Dec (end of Week 3)

- Average of the three weeks: (21 + 28 + 48) / 3 ≈ **32 cards / week**; Week 3 alone 48.
- Done or in review since the 17 Dec list: persistence (HD-111), Ticket API (HD-120), transition endpoints with reopen, priority and ProblemDetail (HD-121), ticket history, reopen, response deadline met, auto-close, resolution deadlines, SR-25, hold / resume in the domain, overdue and DashboardService, CR-1 escalation (3 cards), fault injection, Docker image in CI, ticket form for NFR-3, process improvements 1 and 2 (this update).
- Still open (my count, to confirm on 24 Dec): cancel; hold / resume endpoints (new, from review #98); dashboard endpoint (HD-132, in progress); NFR measurements; CR-2 On Hold pause; CR-3; traceability and diagrams after the CRs; v0.2 tag; test deploy; deployment and rollback rehearsal; red pipeline evidence; 3 acceptance scenarios automated; usability test (HD-130); independent install test; defect analysis; evidence index; client feedback; final report; quick-start guide; v1.0 tag; demo rehearsal → **≈ 21 items**.
- Time left: 22–29 Dec = 8 days ≈ 1.1 weeks. At the Week 1–3 pace (21–48 cards / week) ≈ 21 items take 0.4–1.0 week, so they fit; at the TDD-card pace (8–12 / week) they take 1.8–2.6 weeks and do not. Most open items are release, quality and document cards, so the real value is closer to the first range, but the last items (final report, demo) cannot start early.
- Inflow: about as many cards were created in Week 3 (48 by 20:57 on 21 Dec, HD-134 later) as were finished (48), so the open scope is not shrinking; review follow-ups keep coming in (e.g. HD-134). Proposal for 24 Dec: cut SR-17, SR-18 and NFR-6 (and CR-3 if still open) and take no new scope after 24 Dec except defects.
