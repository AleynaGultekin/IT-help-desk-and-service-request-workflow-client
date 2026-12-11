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

## Weekly summary

| Week | Dates | Throughput | Avg cycle time (days) | Max cycle time (days) | Avg WIP | Oldest open item (ID, age) | WIP violations |
|---|---|---|---|---|---|---|---|
| 1 | 2026-12-01 – 2026-12-07 | 21 | 0 (Jira: 49.97 min) | < 1 | 0 (end of day) | – | 1 |
| 2 | 2026-12-08 – 2026-12-14 (as of 11 Dec) | 27 | < 1 (Jira: about 2–14 h) | < 1 | 1 (end of 11 Dec) | HD-72, < 1 day | 1 |
| 3 | | | | | | | |
| 4 | | | | | | | |
| 5 | | | | | | | |
| 6 | | | | | | | |

## Cycle time per card

| Card | Type | Entered In Progress | Entered Done | Cycle time (days) |
|---|---|---|---|---|
| HD-7 … HD-22, HD-45, HD-51–54 (21 cards) | Task (HD-52: Task) | 2026-12-03 | 2026-12-03 | 0 |

**Cycle Time Source:** The average cycle time is based on Jira's *Reports → Cycle Time* chart, specifically the data point for December 3. All 21 Week 1 cards were both created and moved to Done on December 3, confirming that they were completed on the same day. Jira reports an average cycle time of 49.97 minutes, which is less than one day and is therefore represented as 0 days in the table. HD-7 and HD-8 are included in Jira's reported average; they are excluded only from calculations based on commit timestamps.

**Week 2 source (as of 11 Dec):** Throughput is the JQL `project = HD AND status CHANGED TO Done DURING ("2026-12-08", "2026-12-11 23:59")` = 27 cards; Jira's report overview also shows 27 completed in the last 7 days. Cycle time comes from Jira's *Reports → Cycle time* chart, which shows averages per creation day in hours: between about 2 and 14 hours for every group, so less than one day. WIP and the oldest item come from the board (Backlog 9, Ready 0, In Progress 1, Review 0, Done 48). Screenshots were taken on 12 Dec between 00:02 and 00:08: `docs/evidence/2026-12-12-board.png`, `-cfd.png`, `-cycle-time.png`, `-reports-overview.png`. The week ends on 14 Dec; if more cards reach Done before then, this row is updated.

## WIP violations

| Date | Column | Count / limit | Card | Reason | Discussed in meeting |
|---|---|---|---|---|---|
| 2026-12-03 | In Progress | 20 / 3 | HD-23 … HD-44 | Tooling error, not real work: the backlog CSV was imported twice and the duplicate set landed in In Progress. Duplicates were deleted the same day; HD-1 … HD-22 kept. | Next team meeting (Thu) |
| 2026-12-09 | Review | 5 / 2 | HD-62, HD-63, HD-66, HD-68, HD-69 | HD-62 and HD-63 were already waiting for review in the evening while one reviewer (Sinem) was unavailable; HD-66 (~23:00), HD-68 (23:46) and HD-69 (~23:49) were moved in on top, as the Jira comments on these cards say. HD-69 was moved in before merging so its history shows Review. Back within the limit on 10 Dec (HD-63, HD-69 merged that night, HD-62 on 10 Dec). | Thursday 10 Dec (agenda: Review bottleneck) |

## Bottlenecks and improvements

| # | Observed problem (with metric) | Action | Started | Before | After | Kept? |
|---|---|---|---|---|---|---|
| I-1 | Review bottleneck: Review 5/2 on 9 Dec (WIP violation) | First 30 minutes of each working day for reviews; no card moves to Review while it is full (D8) | 2026-12-10 | Review 5/2 (9 Dec) | Review 0 at the end of 11 Dec | Yes – measure again in Week 3 |
| I-2 | | | | | | |
