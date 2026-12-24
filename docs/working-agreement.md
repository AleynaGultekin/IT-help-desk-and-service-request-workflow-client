# Team Working Agreement

Group 9 - IT Help Desk (Topic 4), Kanban

Members: Aleyna Gültekin, Esra Sepik, Sinem Tanrıver

Agreed on: 3 Dec 2026 · Updated: 24 Dec 2026 (team meeting, decisions D21, D22, D23, D34); 10 Dec 2026 (team meeting, decisions D1, D2, D4, D5, D6, D8, D9, D11)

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

## Reviews

- The first 30 minutes of each working day are for reviews. (D8)
- A card is not moved to Review while the Review column is full – first review someone else's PR. (D8, improvement action I-1)
- No new PR while Review is full (2/2): review an open PR first. (D21, 24 Dec 2026)

## Pairing

- At least one pair session per week. (D9)
- Every session is logged in `docs/pairing-log.md` in the shared format (date, duration, driver, navigator, card, mode, what we did, what we learned). (D5, D9)
- Pair commits carry a `Co-authored-by:` line for the navigator.

## Tests

- New tests use AssertJ and Given / When / Then. Existing tests are not rewritten only for style; they are aligned when they are changed anyway. (D2)
- TDD: Red, Green and Refactor are separate commits, and each cycle has an evidence file in `docs/tdd/HD-<number>.md`.

## API conventions

- 400, 403 and 409 errors use one format: Spring `ProblemDetail` (`status`, `title`, `detail`); validation errors add an `errors` map (field → message). (D1)

## AI use

- AI use is not banned but controlled. (D6)
- Every use is logged in `docs/ai-usage.md`: who, purpose, and what we checked or changed.
- The developer stays responsible for the code and the tests: every Red, Green and Refactor step is run and committed by the developer, who must be able to explain it.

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
- for PRs that change code, tests or the build: `./mvnw -B verify` passed locally without the `DEMO_*` variables before the PR was opened (D34, DEF-6 – since 24 Dec 2026; documentation-only PRs rely on CI)

Unfinished cards are not moved to Done because a deadline has arrived.

A release (v0.1, v0.2, v1.0) is ready when all its cards are Done, CI is green on that commit, the Docker image is built from that commit and the app starts and passes the health check. Deployment to the test environment needs approval from one member.

## Git

- One short-lived branch per card: `HD-<number>-<short-name>`, e.g. `HD-12-reopen-limit`
- Commit messages start with the card key: `HD-12: Reject third reopen attempt`
- A new Flyway migration number is written on the card before coding, so two branches never use the same number. (D23)
- Only Sinem edits the summary line of `docs/traceability.md`; everyone else updates only the rows of their own SRs. (D24)
- "Automatically delete head branches" is on: after a merge the PR branch is deleted on GitHub. Pull (or check the PR) before pushing to a branch whose PR may already be merged – a late push recreates the branch (happened with HD-157 after #124).
- Merge commit titles are the PR title followed by the PR number, e.g. `HD-12: Reject third reopen attempt (#40)`, so the PR title starts with the card key. (D4, changed by D22 on 24 Dec 2026)
    - How: the repo default merge message is "Pull request title"; merge with "Create a merge commit" and do not edit the message. Before this change (merged on 24 Dec 2026) the title was written by hand as `HD-12: Merge pull request #40 – <title>`.
- Changes go into main only through a pull request. main is protected: CI must pass and 1 approval is required.
- Every PR is reviewed by another member. If two of us paired on it, the third member reviews.
- Only merge commits: squash and rebase merging are turned off in the repo settings, so TDD (Red/Green/Refactor) commits and their hashes stay in the history (checked 24 Dec 2026, `docs/evidence/2026-12-24-merge-settings.png`).
- Emergency merge without review: the reason is written in the PR and it is reviewed afterwards.
- Releases are tagged (v0.1, v0.2, v1.0) on a green commit of main.
- No passwords or real personal data are committed; we use .env.example and synthetic data.

## Meetings

- Team meeting: every Thursday at 20:00, online (about 30 minutes). We go through the board, look at the flow metrics and choose one improvement.
- Meeting notes go into `docs/meetings/` with decisions, owners, due dates and open items. Note taking rotates in the team. (D11)

Between meetings we keep our Jira cards up to date and talk in our team chat.

## Change history

| Version | Date | Change |
| --- | --- | --- |
| 1.0 | 3 Dec 2026 | First version |
| 1.1 | 10 Dec 2026 | Team meeting decisions: review slot and full-Review rule (D8), weekly pairing and shared pairing log (D5, D9), test style (D2), AI use section (D6), merge titles and how to set them (D4), error format under API conventions (D1), meeting notes and rotating note taker (D11) – see `docs/meetings/2026-12-10-team.md` |
| 1.2 | 24 Dec 2026 | Team meeting decisions: no new PR while Review is full (D21), merge commit title from the PR title via the repo setting (D22, new D4), migration number reserved on the card (D23), `verify` without `DEMO_*` before a PR added to the DoD (D34); only merge commits allowed (squash and rebase were found enabled and turned off) – see `docs/meetings/2026-12-24-team.md`; after the review by Sinem: D24 (traceability summary line), DoD item scoped to code / test / build PRs, note on auto-deleted PR branches |
