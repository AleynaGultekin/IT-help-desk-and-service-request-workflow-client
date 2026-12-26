# Kanban Policies – Group 9 IT Help Desk

> Owner: Aleyna Gültekin (Kanban & process owner)
> Status: v1.0 – based on `docs/working-agreement.md` (agreed on 3 Dec 2026 by Aleyna, Esra, Sinem).
> If this file and the working agreement ever disagree, the working agreement wins and this file is fixed in a PR.

Board: Jira, project key `HD`, Kanban template.
Columns: **Backlog → Ready → In Progress → Review → Done**

---

## 1. Work item

A work item (card) is one of:

| Type | Example | Jira issue type |
|---|---|---|
| User story | "As a requester, I want to create a ticket…" | Story |
| Bug / defect | "Reopen counter is not reset…" | Bug |
| Technical task | CI setup, Docker Compose, Spring Boot skeleton | Task |
| Documentation / process task | SRS v0, risk register | Task |

Rules:
- A card should take **3 days or less**. If it is larger, it is split before it enters Ready.
- Every card has a Jira ID (`HD-n`), a short English title and a description.
- A story card links to its requirement ID (e.g. `UR-1`, `SR-4`) once requirements exist.
- All card text, comments, branch names and commit messages are in **English**.

## 2. Columns, WIP limits and entry/exit policies

| Column | WIP limit | Entry policy | Exit policy |
|---|---|---|---|
| Backlog | none | Anyone may add a card. It has a Jira ID and a short description. | Card is prioritised and linked to its requirement ID (if it is a story). |
| Ready | **4** | Acceptance criteria written in Given–When–Then; no open dependencies; estimated size ≤ 3 days. | A person (or a pair) assigns the card to themselves. |
| In Progress | **3** (max. 1 per person; a pair counts as 1) | A feature branch exists, named `HD-<id>-short-name`. | Code written test-first (TDD where applicable), tests green locally, pull request opened. |
| Review | **2** | PR is open and CI is green. | Approved by another member (by a third member if the work was paired); all review comments resolved; PR merged. |
| Done | none | The full Definition of Done (section 6) is met. | — |

Pull rule: cards are **pulled**, never pushed. Before starting new work, check whether you can help finish something in Review (stop starting, start finishing).

## 3. Blocked policy

- A blocked card **stays in its column**; it is not moved back.
- Mark it with the Jira **Flag** and write the reason as a comment (`BLOCKED: <reason>, waiting for <who/what>`).
- A blocked card still counts toward the WIP limit.
- A card blocked for **more than 1 day** is the first topic of the next board walk / weekly meeting.
- When unblocked: remove the flag and add a comment with the date and how it was resolved.

## 4. WIP limit violation and expedite policy

- Exceeding a limit is allowed only as an explicit, recorded decision.
- Whoever causes the violation writes a Jira comment on the card: `WIP VIOLATION: <column> <n>/<limit> – reason: …`.
- The violation is logged in `docs/flow-metrics.md` (section "WIP violations") and discussed in the weekly improvement meeting.
- Violations are **never hidden or retro-fixed**; they are evidence for process improvement.
- **Expedite:** a critical defect that breaks `main` or blocks a demo may enter In Progress above the limit. The exception is recorded as a comment and reviewed at the next improvement meeting.

## 5. Flow metrics (definitions)

Recorded weekly in `docs/flow-metrics.md`, using Jira reports (Cumulative Flow Diagram, Control Chart).

| Metric | Definition |
|---|---|
| **WIP** | Number of cards in In Progress + Review at a given moment (sampled daily). |
| **Throughput** | Number of cards that entered Done during the week. |
| **Cycle time** | Elapsed calendar days from the moment a card **enters In Progress** to the moment it **enters Done**. |
| **Work item age** | For an unfinished card: calendar days from the moment it entered In Progress until today. |

## 6. Definition of Done (DoD)

Same as `docs/working-agreement.md`. A card is Done only when **all** apply:

1. Acceptance criteria are met.
2. Related tests pass.
3. The PR was reviewed by another member (by the third member for paired work).
4. GitHub Actions CI is green.
5. Affected documentation is updated.
6. No open critical bug blocks use of the feature.
7. For PRs that change code, tests or the build: `./mvnw -B verify` passed locally without the `DEMO_*` variables before the PR was opened (D34, DEF-6 – since 24 Dec 2026; documentation-only PRs rely on CI).

Unfinished cards are not moved to Done because a deadline has passed.
If the DoD changes, `docs/working-agreement.md` is updated first and this file follows in the same PR.

## 7. Git conventions (linked to the board)

- Branch: `HD-<id>-short-name` (e.g. `HD-12-ticket-reopen`)
- Commit: `HD-<id>: <imperative message>` (e.g. `HD-12: add reopen limit check`)
- `main` is protected: PR required, CI green required, at least 1 approval.
- Review comments must address behaviour, tests or requirements – "LGTM" alone is not a review.
- TDD commits carry a phase marker: `HD-12: RED – …`, `HD-12: GREEN – …`, `HD-12: REFACTOR – …`. The RED failure must be an assertion failure; its output and commit hashes go to `docs/tdd/HD-<id>.md`.
- Merge commit title = PR title + PR number, set by the repo default "Pull request title" (D4, changed by D22 on 24 Dec 2026), e.g. `HD-12: Reject third reopen attempt (#40)`.
- Merge strategy: merge commit only – squash and rebase merging are turned off in the repo settings (24 Dec 2026). If a squash is ever needed, tag `tdd/HD-<id>` first.
- No new PR while Review is full (D21); a new migration number is written on the card before coding (D23); only Sinem edits the traceability summary line (D24).

Full details: `docs/working-agreement.md`.

## 8. Meetings (cadence)

| Meeting | When | Length | Content |
|---|---|---|---|
| Team meeting | Thursdays, 20:00, online | ~30 min | Walk the board (blocked and aged cards first), check flow metrics and WIP violations, pick 1 improvement action. |

Notes go to `docs/meetings/YYYY-MM-DD-<type>.md` using `docs/meetings/TEMPLATE.md`.

## 9. Change history

| Version | Date | Change | Reason | Decided by |
|---|---|---|---|---|
| 1.0 | 2026-12-03 | Initial version, aligned with docs/working-agreement.md (DoD, card size, meetings) | Review feedback on PR (HD-14) | Aleyna, reviewed by Sinem |
| 1.1 | 2026-12-24 | DoD item 7 (`verify` without `DEMO_*`, D34); merge title from the PR title (D22, new D4); merge commits only; no PR while Review is full (D21); migration number on the card (D23) ; D24; DoD item 7 scoped to code / test / build PRs (review by Sinem) | Team meeting 24 Dec 2026 (`docs/meetings/2026-12-24-team.md`), working agreement v1.2 | Team; written by Aleyna |
