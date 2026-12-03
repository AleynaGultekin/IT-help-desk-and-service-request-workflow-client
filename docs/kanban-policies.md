# Kanban Policies – Group 9 IT Help Desk

> Owner: Aleyna Gültekin (Kanban & process owner)
> Status: **DRAFT v0.1** – to be reviewed and approved by the whole team in the Week 1 kick-off meeting.
> Approved on: `YYYY-MM-DD` by: `Aleyna, Esra, Sinem` (fill in after the meeting, link the meeting note)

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
- A card must be finishable in **at most 2–3 working days**. If it is larger, it is split before it enters Ready.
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

Same as `docs/working-agreement.md`, section 1.1. A card is Done only when **all** apply:

1. Its acceptance criteria are met and are covered by automated tests.
2. Core business rules were developed test-first (Red → Green → Refactor); representative cycles are recorded in `docs/tdd/`.
3. All tests pass locally and in GitHub Actions on the pull request.
4. The pull request was reviewed and approved by a member who did not write the change (the third member for paired work).
5. Review comments are resolved or answered in writing.
6. The change is merged into `main`, and `main` is green after the merge.
7. Affected documentation is updated: SRS, traceability matrix, diagrams, README or setup guide.
8. No unresolved critical defect prevents the intended use of the feature.

If the DoD changes, both files are updated in the same PR and the change is recorded with its date.

## 7. Git conventions (linked to the board)

- Branch: `HD-<id>-short-name` (e.g. `HD-12-ticket-reopen`)
- Commit: `HD-<id>: <imperative message>` (e.g. `HD-12: add reopen limit check`)
- `main` is protected: PR required, CI green required, at least 1 approval.
- Review comments must address behaviour, tests or requirements – "LGTM" alone is not a review.
- TDD commits carry a phase marker: `HD-12: RED – …`, `HD-12: GREEN – …`, `HD-12: REFACTOR – …`. The RED failure must be an assertion failure; its output and commit hashes go to `docs/tdd/HD-<id>.md`.
- Merge strategy: merge commit, no squash. If a squash is ever needed, tag `tdd/HD-<id>` first.

Full details: `docs/working-agreement.md`.

## 8. Meetings (cadence)

| Meeting | When | Length | Content |
|---|---|---|---|
| Board walk | `<days/time – agree in kick-off>` | 10 min | Walk the board right to left; blocked and aged cards first. |
| Improvement meeting | `<day/time – agree in kick-off>`, weekly | 30 min | Review metrics, WIP violations, pick 1 improvement action. |

Notes go to `docs/meetings/YYYY-MM-DD-<type>.md` using `docs/meetings/TEMPLATE.md`.

## 9. Change history

| Version | Date | Change | Reason | Decided by |
|---|---|---|---|---|
| 0.1 | `YYYY-MM-DD` | Initial draft | Week 1 setup | Draft by Aleyna, pending team approval |
