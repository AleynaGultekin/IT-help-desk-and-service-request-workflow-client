# Risk Register – Group 9 IT Help Desk

> Owner: Aleyna Gültekin. Reviewed at every checkpoint; top risks go into the interim and final reports.
> Scale: Probability / Impact = Low · Medium · High. Score = P × I (L=1, M=2, H=3).

| ID | Risk | Probability | Impact | Score | Mitigation | Owner | Status | Last reviewed |
|---|---|---|---|---|---|---|---|---|
| R1 | TDD Red commits get lost (squash, forgotten commit) | Medium | High | 6 | RED/GREEN/REFACTOR markers in commit messages; merge commits only (squash and rebase merging disabled on GitHub); TDD checkbox in PR template; tag `tdd/HD-xx` only if a squash is ever needed (working agreement) | All | Open | 2026-12-03 |
| R2 | Not enough time until the final deadline (29 Dec, moved forward from the plan), scope grows | High | High | 9 | Forecast from weekly throughput (HD-103: about 40 card-sized items, fits only at about 24 cards per week, no buffer); CR-3 dropped (D13), so CR-2 can no longer be cut; compressed schedule (D14); dashboard = one endpoint (D18); card size up to 3 days | Aleyna | Open | 2026-12-19 |
| R3 | Cards pile up in Review (only 3 members) | High | Medium | 6 | Review WIP limit 2; first task of each working day is reviewing (I-1). Happened again: Review 5/2 on 9 Dec and 3/2 on 17 Dec (flow-metrics); I-1 before/after on 21 Dec | Aleyna | Open | 2026-12-19 |
| R4 | Role-player / instructor feedback is delayed | Medium | Medium | 4 | Record open question + assumption; never invent answers | Sinem | Open | 2026-12-03 |
| R5 | Docker / Testcontainers do not run in CI | Low | Medium | 2 | Set up in Weeks 1–2; real PostgreSQL instead of H2. Verified 3 Dec 2026: CI ran the Testcontainers smoke test green (PR #5, #9) | Esra | Mitigated | 2026-12-03 |
| R6 | Time-dependent tests are flaky | Low | High | 3 | Injected `Clock` everywhere, never the real system clock. Clock bean in place (HD-9, PR #3); deadline, reopen-window and history tests now use Clock.fixed / Clock.offset (HD-56, HD-89, HD-91, HD-102, HD-107); no flaky run so far (to confirm by Esra) | Esra | Mitigated | 2026-12-19 |
| R7 | One member's individual evidence stays weak | Low | High | 3 | At least 1 TDD cycle + PR + review per person; contribution table | All | Open | 2026-12-03 |
| R8 | Board history does not reflect real work (cards moved in bulk later) | Medium | High | 6 | Move cards when work actually changes state; board review in the Thursday team meeting. Happened on 17 Dec: HD-101 went from Backlog straight to Review (cycle time not measurable), recorded as an incident | Aleyna | Open | 2026-12-19 |
| R9 | Commits reach `main` without a PR (direct push / force push rewrites history) | Medium | High | 6 | Branch protection on `main`: PR + 1 approval + required CI check `build`, no bypass, no force push (enabled 3 Dec 2026, HD-11) | Aleyna | Mitigated | 2026-12-03 |
| R10 | Local environment differences block setup (port 5432 already in use, `source .env` not available on Windows) | Medium | Medium | 4 | Configurable `DB_PORT` and README setup notes (HD-12); add a Windows/PowerShell note | Esra | Open | 2026-12-03 |
| R11 | Merge titles without the card key or the real PR number break the trace from requirement to merge | Medium | Medium | 4 | D4 rule; I-2 / D15: merge only with `gh pr merge ... --subject`; real PR numbers recorded in section 5 of the traceability matrix. Seen: HD-67 (#38), HD-77 (#64), HD-83 (default title, 2e0a230), HD-92 (#55), HD-93 (#60), HD-108 (#73) | Aleyna | Open | 2026-12-19 |
| R12 | Testcontainers tests cannot run on a member's machine without Docker, so Red/Green runs only in CI | Low | Medium | 2 | Docker Desktop installed on 19 Dec (HD-111); CI runs the full suite anyway (R5) | Aleyna | Mitigated | 2026-12-19 |

R8–R12 are not in the original plan. R9 comes from a real event on 3 Dec 2026 (bootstrap commit pushed directly to `main`; later a commit with a wrong card key was pushed directly to `main` and its message was rewritten twice with force push (`2b560e1` → `89e072d` → `4df4ecb`)); R10 from local setup problems found while testing HD-12. R11 comes from the merge titles found on 17 Dec (team meeting, D15); R12 from setting up Docker Desktop for HD-111 on 19 Dec.

## Review log

| Date | Reviewed by | Changes |
|---|---|---|
| 2026-12-03 | Aleyna | Initial register created from the project plan; R9 added after the direct-push / force-push incident |
| 2026-12-03 | Aleyna (review by Esra) | Fixed table break before R9; R1 aligned with merge-commit policy; R5 set to Mitigated (CI evidence); R6 mitigation updated; R10 added |
| 2026-12-19 | Aleyna | R2 for the 29 Dec deadline (HD-103, D13, D14, D18); R3 and R8 with the Week 3 events; R6 set to Mitigated (to confirm by Esra); R11 and R12 added (HD-114) |
