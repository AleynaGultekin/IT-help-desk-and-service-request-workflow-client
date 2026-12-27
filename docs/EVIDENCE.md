# Evidence index – Group 9, IT Help Desk (Kanban)

Every deliverable the assignment asks for, with the file that proves it. Release under assessment: **v1.0** – tag `v1.0` → commit `66597a9` (tagged 27 Dec 2026; CI run 52086729733: build and image green; image `ghcr.io/aleynagultekin/helpdesk:v1.0`). Release notes: `docs/releases/v1.0.md`. Documents added after the tag (Week 4 flow metrics, report cells) are read from the latest `main`.

| Deliverable | Evidence |
|---|---|
| Proposal | `docs/proposal.md` |
| Quick start (setup, run, tests) | `README.md` |
| Elicitation – interview, document analysis, reviews, written answers | `docs/elicitation/` |
| Final client acceptance of v1.0 (week 6) – accepted as the delivered MVP | `docs/elicitation/v1.0-acceptance-raw.md`, `docs/evidence/2026-12-27-v1.0-acceptance-whatsapp-1.png` |
| SRS – user, system and non-functional requirements | `docs/SRS.md` |
| Change requests (CR-1 – CR-6) and impact analyses | `docs/change-log.md`, `docs/change-requests/` |
| Specifications and acceptance criteria | `docs/specifications.md` |
| Acceptance tests (scenarios 1 – 3, real HTTP) | `docs/acceptance-tests.md` |
| UML (use cases, classes, states, sequences) and their changes | `docs/uml/`, `docs/uml/CHANGES.md` |
| Traceability (UR → SR → card → test → commit → PR) | `docs/traceability.md` |
| TDD records (Red / Green / Refactor with hashes) | `docs/tdd/` |
| Pairing log | `docs/pairing-log.md` |
| NFR measurements (NFR-1, NFR-5) | `docs/nfr/` |
| NFR-3 usability test | `docs/usability/NFR-3-usability-test.md` |
| NFR-4 independent install test | `docs/install-test/install-test-protocol.md` |
| Coverage (JaCoCo 80 % gate) | `docs/coverage.md` |
| Licenses – third-party dependencies and the project's own license | `docs/third-party-licenses.txt`, `README.md` (section "License") |
| CI and quality gates – `mvn -B verify` on every push and PR (incl. the JaCoCo 80 % gate), image to GHCR for main and `v*` tags | `.github/workflows/ci.yml` |
| Fault injection | `docs/fault-injection.md` |
| Defect log | `docs/defect-log.md` |
| Releases (v0.1, v0.2, v1.0) | `docs/releases/` |
| Deploy and rollback | `docs/deploy.md` |
| Rollback rehearsal | `docs/releases/rollback-rehearsal-2026-12-26.md` |
| Kanban policies, working agreement | `docs/kanban-policies.md`, `docs/working-agreement.md` |
| Jira board – all 153 cards with status, comments and links (CSV export 27 Dec 2026, account ids removed) | `docs/evidence/2026-12-27-jira-export.csv`, `docs/evidence/2026-12-27-jira-export.md` |
| Flow metrics and forecast | `docs/flow-metrics.md` |
| Meetings and decisions (D1 – D37) | `docs/meetings/` |
| Risk register | `docs/risks.md` |
| AI use log | `docs/ai-usage.md` |
| Screenshots and raw evidence | `docs/evidence/` |
| Final report (sections per member) | `docs/report/` |

Status counts (27 Dec 2026, `docs/traceability.md`): system requirements 20 ✅ / 4 🟡 / 0 ⏳ / 2 deferred of 26; NFRs 6 ✅ / 2 🟡 / 1 ⏳ / 1 removed.
