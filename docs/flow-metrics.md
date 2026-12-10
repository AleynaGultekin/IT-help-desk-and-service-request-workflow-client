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

## Weekly summary

| Week | Dates | Throughput | Avg cycle time (days) | Max cycle time (days) | Avg WIP | Oldest open item (ID, age) | WIP violations |
|---|---|---|---|---|---|---|---|
| 1 | 2026-12-01 – 2026-12-07 | 21 | 0 (Jira: 49.97 min) | < 1 | 0 (end of day) | – | 1 |
| 2 | | | | | | | |
| 3 | | | | | | | |
| 4 | | | | | | | |
| 5 | | | | | | | |
| 6 | | | | | | | |

## Cycle time per card

| Card | Type | Entered In Progress | Entered Done | Cycle time (days) |
|---|---|---|---|---|
| HD-7 … HD-22, HD-45, HD-51–54 (21 cards) | Task (HD-52: Task) | 2026-12-03 | 2026-12-03 | 0 |

**Cycle Time Source:** The average cycle time is based on Jira's *Reports → Cycle Time* chart, specifically the data point for December 3. All 21 Week 1 cards were both created and moved to Done on December 3, confirming that they were completed on the same day. Jira reports an average cycle time of 49.97 minutes, which is less than one day and is therefore represented as 0 days in the table. HD-7 and HD-8 are included in Jira's reported average; they are excluded only from calculations based on commit timestamps.

## WIP violations

| Date | Column | Count / limit | Card | Reason | Discussed in meeting |
|---|---|---|---|---|---|
| 2026-12-03 | In Progress | 20 / 3 | HD-23 … HD-44 | Tooling error, not real work: the backlog CSV was imported twice and the duplicate set landed in In Progress. Duplicates were deleted the same day; HD-1 … HD-22 kept. | Next team meeting (Thu) |
| 2026-12-09 | Review | 5 / 2 | HD-62, HD-63, HD-66, HD-68, HD-69 | Three PRs already waited for review in the evening while one reviewer (Sinem) was unavailable; HD-68 (23:46) and HD-69 (~23:49) were moved in on top. HD-69 was moved in before merging so its history shows Review. Back within the limit on 10 Dec (HD-63, HD-69 merged that night, HD-62 on 10 Dec). | Thursday 10 Dec (agenda: Review bottleneck) |

## Bottlenecks and improvements

| # | Observed problem (with metric) | Action | Started | Before | After | Kept? |
|---|---|---|---|---|---|---|
| I-1 | | | | | | |
| I-2 | | | | | | |
