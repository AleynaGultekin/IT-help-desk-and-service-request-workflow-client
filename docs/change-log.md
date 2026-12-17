# Change Log

> Owner: Sinem Tanrıver. Starts from the SRS v1.0 baseline (10 Dec 2026).
> Every change to a baselined requirement gets a row here before it is implemented.

| ID | Date | Requested by | Change | Reason | Affected requirements | Impact | Decision | Status |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| CR-1 | 2026-12-17 | Instructor – change challenge for Topic 4 in the assignment ("add a priority-based escalation policy") | Add a priority-based escalation policy | The IT Unit Manager must see and react to High and Critical tickets that miss their deadlines (stakeholder goal: meet deadlines, see delays) | UR-6, SR-11, SR-12, SR-15; new system requirements to be added; `DeadlineCalculator` and its tests (HD-56, HD-79); dashboard | Changes the implemented deadline/overdue rule: an overdue High/Critical ticket is flagged as escalated, recorded in the history and shown on the dashboard. Details in `docs/change-requests/CR-1-impact.md` | Accepted as the change challenge (from the assignment). Rules approved by the client role-player (Sümeyye Nur Genç, IT Unit Manager) on 17 Dec 2026 – answers in `docs/elicitation/cr-1-answers-raw.md`, decision E1 – E9 and open points O1 – O3 in the impact analysis. SRS v1.1: UR-6, new SR-21 – SR-24 | Approved – not implemented (TDD cycle #6, Esra) |
| CR-2 | 2026-12-10 | Client role-player (requirements review 2, G1) | Pause the deadline clock while a ticket is On Hold | Waiting for the requester or a spare part should not count against the technician (R1) | A5, SR-11, SR-14, SR-15; `DeadlineCalculator` and its tests (HD-56) | Deadlines need the time spent On Hold; existing deadline tests must be reviewed and some changed or removed; open question: does the first-response deadline pause too? | Proposed – needs instructor approval with the week 3 report (project plan) | Proposed |

CR-1 is the change challenge given for Topic 4 in the assignment (no different change was issued by the instructor). Requests are ordered by ID.
