# Risk Register – Group 9 IT Help Desk

> Owner: Aleyna Gültekin. Reviewed at every checkpoint; top risks go into the interim and final reports.
> Scale: Probability / Impact = Low · Medium · High. Score = P × I (L=1, M=2, H=3).

| ID | Risk | Probability | Impact | Score | Mitigation | Owner | Status | Last reviewed |
|---|---|---|---|---|---|---|---|---|
| R1 | TDD Red commits get lost (squash, forgotten commit) | Medium | High | 6 | Tag `tdd/HD-xx` for every cycle; TDD checkbox in PR template; never squash before tagging | All | Open | 2026-12-03 |
| R2 | Six weeks are not enough, scope grows | High | High | 9 | Keep dashboard (C6) as Should; card size ≤ 3 days; forecast remaining scope from weekly throughput | Aleyna | Open | 2026-12-03 |
| R3 | Cards pile up in Review (only 3 members) | High | Medium | 6 | Review WIP limit 2; first task of each working day is reviewing | Aleyna | Open | 2026-12-03 |
| R4 | Role-player / instructor feedback is delayed | Medium | Medium | 4 | Record open question + assumption; never invent answers | Sinem | Open | 2026-12-03 |
| R5 | Docker / Testcontainers do not run in CI | Medium | Medium | 4 | Set up in Weeks 1–2; use real PostgreSQL instead of H2 | Esra | Open | 2026-12-03 |
| R6 | Time-dependent tests are flaky | Medium | High | 6 | Injected `Clock` everywhere, never the real system clock | Esra | Open | 2026-12-03 |
| R7 | One member's individual evidence stays weak | Low | High | 3 | At least 1 TDD cycle + PR + review per person; contribution table | All | Open | 2026-12-03 |
| R8 | Board history does not reflect real work (cards moved in bulk later) | Medium | High | 6 | Move cards when work actually changes state; board walk on shared days | Aleyna | Open | 2026-12-03 |

| R9 | Commits reach `main` without a PR (direct push / force push rewrites history) | Medium | High | 6 | Branch protection on `main`: PR + 1 approval + required CI check `build`, no bypass, no force push (enabled 3 Dec 2026, HD-11) | Aleyna | Mitigated | 2026-12-03 |

R8 and R9 are not in the original plan. R9 comes from a real event on 3 Dec 2026 (bootstrap commit pushed directly to `main`, later a force push to remove a wrongly keyed commit).

## Review log

| Date | Reviewed by | Changes |
|---|---|---|
| 2026-12-03 | Aleyna | Initial register created from the project plan; R9 added after the direct-push / force-push incident |
