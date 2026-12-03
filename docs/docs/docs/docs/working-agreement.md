# Team Working Agreement

Group 9 - IT Help Desk (Topic 4), Kanban

Members: Aleyna Gültekin, Esra Sepik, Sinem Tanrıver

Agreed on: 16 Nov 2026

## Workflow

Board: Backlog -> Ready -> In Progress -> Review -> Done

- The workflow starts when a card enters Backlog and ends when it reaches Done.
- A card (work item) is a user story, a bug or a technical task. It should take 3 days or less; bigger cards are split.

| Column | WIP limit | Can enter when | Can leave when |
| --- | --- | --- | --- |
| Backlog | - | it has a title and a short description | it is prioritised and linked to a requirement |
| Ready | 4 | it has acceptance criteria and no blockers | someone takes it |
| In Progress | 3 (1 each) | a branch is opened | tests pass locally and a PR is opened |
| Review | 2 | the PR is open and CI is green | someone else approves and it is merged |
| Done | - | Definition of Done is met | - |

- Blocked cards: the card stays in its column, is flagged in Jira and the reason is written as a comment. If it is blocked for more than a day, we discuss it at the next board walk.
- WIP limit breaches: we write the reason as a comment and review all breaches at the weekly improvement meeting.

## Flow metrics

We record these every week in `docs/flow-metrics.md`:

- WIP: cards in In Progress + Review
- Throughput: cards that reached Done that week
- Cycle time: from the moment a card enters In Progress until it enters Done (days)
- Work item age: how long an unfinished card has been in In Progress

## Definition of Done

A card can go to Done only if:

- the acceptance criteria are met
- the related tests pass
- the change was reviewed by another member
- CI is green
- the related docs are updated
- there is no open critical bug that blocks its use

Unfinished cards are not moved to Done because a deadline has arrived.

A release (v0.1, v0.2, v1.0) is ready when all its cards are Done, CI is green on that commit, the Docker image is built from that commit and the app starts and passes the health check. Deployment to the test environment needs approval from one member.

## Git

- One short-lived branch per card: `HD-<number>-<short-name>`, e.g. `HD-12-reopen-limit`
- Commit messages start with the card key: `HD-12: Reject third reopen attempt`
- Changes go into main only through a pull request. main is protected: CI must pass and 1 approval is required.
- Every PR is reviewed by another member. If two of us paired on it, the third member reviews.
- We merge without squashing so TDD (Red/Green/Refactor) commits stay in the history.
- Emergency merge without review: the reason is written in the PR and it is reviewed afterwards.
- Releases are tagged (v0.1, v0.2, v1.0) on a green commit of main.
- No passwords or real personal data are committed; we use .env.example and synthetic data.

## Meetings

# Team Working Agreement

Group 9 - IT Help Desk (Topic 4), Kanban

Members: Aleyna Gültekin, Esra Sepik, Sinem Tanrıver

Agreed on: 16 Nov 2026

## Workflow

Board: Backlog -> Ready -> In Progress -> Review -> Done

- The workflow starts when a card enters Backlog and ends when it reaches Done.
- A card (work item) is a user story, a bug or a technical task. It should take 3 days or less; bigger cards are split.

| Column | WIP limit | Can enter when | Can leave when |
| --- | --- | --- | --- |
| Backlog | - | it has a title and a short description | it is prioritised and linked to a requirement |
| Ready | 4 | it has acceptance criteria and no blockers | someone takes it |
| In Progress | 3 (1 each) | a branch is opened | tests pass locally and a PR is opened |
| Review | 2 | the PR is open and CI is green | someone else approves and it is merged |
| Done | - | Definition of Done is met | - |

- Blocked cards: the card stays in its column, is flagged in Jira and the reason is written as a comment. We tell the team in our chat, and if it is blocked for more than a day we discuss it at the next team meeting.
- WIP limit breaches: we write the reason as a comment and review all breaches at the weekly team meeting.

## Flow metrics

We record these every week in `docs/flow-metrics.md`:

- WIP: cards in In Progress + Review
- Throughput: cards that reached Done that week
- Cycle time: from the moment a card enters In Progress until it enters Done (days)
- Work item age: how long an unfinished card has been in In Progress

## Definition of Done

A card can go to Done only if:

- the acceptance criteria are met
- the related tests pass
- the change was reviewed by another member
- CI is green
- the related docs are updated
- there is no open critical bug that blocks its use

Unfinished cards are not moved to Done because a deadline has arrived.

A release (v0.1, v0.2, v1.0) is ready when all its cards are Done, CI is green on that commit, the Docker image is built from that commit and the app starts and passes the health check. Deployment to the test environment needs approval from one member.

## Git

- One short-lived branch per card: `HD-<number>-<short-name>`, e.g. `HD-12-reopen-limit`
- Commit messages start with the card key: `HD-12: Reject third reopen attempt`
- Changes go into main only through a pull request. main is protected: CI must pass and 1 approval is required.
- Every PR is reviewed by another member. If two of us paired on it, the third member reviews.
- We merge without squashing so TDD (Red/Green/Refactor) commits stay in the history.
- Emergency merge without review: the reason is written in the PR and it is reviewed afterwards.
- Releases are tagged (v0.1, v0.2, v1.0) on a green commit of main.
- No passwords or real personal data are committed; we use .env.example and synthetic data.

## Meetings

- Team meeting: every Friday at 20:00, online (about 30 minutes). We go through the board, look at the flow metrics and choose one improvement.
- Client meeting: once a week with the client role-player.

Between meetings we keep our Jira cards up to date and talk in our team chat. Meeting notes go into `docs/meetings/`.

## Change history

| Version | Date | Change |
| --- | --- | --- |
| 1.0 | 16 Nov 2026 | First version |
| 1.1 | 3 Dec 2026 | Meetings reduced to one team meeting and one client meeting per week |

Meeting notes go into `docs/meetings/`.

## Change history

| Version | Date | Change |
| --- | --- | --- |
| 1.0 | 16 Nov 2026 | First version |
