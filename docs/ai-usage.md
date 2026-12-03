# AI Usage Log

We record every use of an AI tool: who used it, for what, and what we changed in the result.

| Date | Member | Tool | Purpose | What we checked or changed |
| --- | --- | --- | --- | --- |
| 3 Dec 2026 | Sinem Tanrıver | An AI assistant | Drafted the interview question list (`docs/elicitation/interview-1-questions.md`) | Reviewed the questions and chose which ones to ask first |
| 3 Dec 2026 | Sinem Tanrıver | An AI assistant | Structured the interview notes from the client's written answers (`docs/elicitation/interview-1-notes.md`) | Checked the summary against the raw answers; the team will confirm the proposed decisions with the client |
| 3 Dec 2026 | Sinem Tanrıver | An AI assistant | Drafted the project proposal (`docs/proposal.md`) | Reviewed all sections; risks and the testable rule to be checked with the team in the PR |
| 3 Dec 2026 | Esra Sepik | Claude (AI assistant) | Step-by-step guidance and file drafts for week 1 setup: `.gitignore` additions, `.env.example`, README, PR template, `application.properties`, `ClockConfig`, smoke test, `ci.yml`, `docker-compose.yml` | Ran every step myself; verified with `mvn verify` locally, CI on each PR, `docker compose up` and starting the app. Made the DB port configurable after a real port conflict on my laptop. All changes reviewed by a teammate (PRs #1, #3, #5, #9, #11) |
| 3 Dec 2026 | Esra Sepik | Claude (AI assistant) | Drafted my PR descriptions, replies to review comments (PRs #1, #3, #5, #9, #11) and Jira comments | Checked each text against what I had actually done and run before posting |
| 3 Dec 2026 | Esra Sepik | Claude (AI assistant) | Helped check the content and drafted the wording of my review comments on PRs #2, #8 and #10 | I ran the checks myself (`git diff` of old vs new file, reading the proposal and risk register line by line against the plan and working agreement) and decided what to request; the wording came from the assistant |
| 3 Dec 2026 | Esra Sepik | Claude (AI assistant) | Drafted team chat messages (review requests, branch protection coordination) | Edited where needed before sending |
| 3 Dec 2026 | Aleyna Gültekin | Claude (AI assistant) | Step-by-step guidance for Jira setup (space, columns, WIP limits, CSV import) and GitHub setup (branch protection, merge settings, GitHub for Atlassian) | Did every step myself in the UI; fixed issues on the way (CSV imported twice → duplicates deleted and logged as a WIP violation) |
| 3 Dec 2026 | Aleyna Gültekin | Claude (AI assistant) | Drafted the initial Jira backlog (CSV) and English column policy texts | Reviewed card texts; checked numbering against the board |
| 3 Dec 2026 | Aleyna Gültekin | Claude (AI assistant) | Drafted `docs/kanban-policies.md`, `risks.md`, `flow-metrics.md`, `meetings/TEMPLATE.md`, `transition-permissions-draft.md` | Changed after team review: aligned DoD, card size and meetings with `working-agreement.md` (Sinem); fixed a table break, updated R1/R5/R6 and added R10 (Esra); added T15/T16 and the 7-day boundary (Sinem) |
| 3 Dec 2026 | Aleyna Gültekin | Claude (AI assistant) | Drafted my PR descriptions and replies, and helped structure my review comments (PRs #1, #3, #5, #7, #11, #15) | I read every diff myself and decided what to approve or request; checked each text against what I had actually seen before posting |
