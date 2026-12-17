# CR-3 – Technician workload limit: questions for the client

- **Status:** **rejected by the team on 17 Dec 2026** (scope, final deadline 29 Dec) – these questions were **not sent** to the client role-player. Kept as a record of the proposal (see `docs/change-log.md`, CR-3).
- **To:** Sümeyye Nur Genç (client role-player, IT Unit Manager)
- **Prepared by:** Sinem Tanrıver (requirements), 17 Dec 2026
- Answers are recorded word for word in `docs/elicitation/cr-3-answers-raw.md` when they arrive, as for CR-1.

## Proposal

A technician can have at most **5 active tickets** at the same time. Active = Assigned, In Progress or On Hold; Resolved and Closed do not count. A 6th assignment or reassignment to that technician is rejected, the ticket and the existing assignments do not change, and the manager sees a message about the limit. The dashboard shows the number of active tickets per technician (for example 4/5).

## Questions

| # | Question | Team assumption until answered |
|---|---|---|
| Q1 | Is a limit of 5 active tickets per technician right for your unit, or should it be a different number? | 5 |
| Q2 | Should On Hold tickets count as active (the technician is waiting, not working)? | Yes, they count |
| Q3 | If a ticket of a technician who is already at the limit is **reopened**, what should happen? | The reopen is allowed (exempt from the limit) and the manager sees a warning |
| Q4 | May a **Critical** ticket be assigned to a technician who is at the limit? | No – the manager assigns it to another technician |
| Q5 | Should the manager be able to override the limit in an emergency? If yes, should the override be recorded? | No override |
| Q6 | Should the dashboard show the workload of every technician to the manager only, or also to the technicians? | Manager only |

## After the answers

- Change log row CR-3: decision and status.
- SRS: new SRs and change history; traceability rows.
- `docs/specifications.md`: acceptance criteria for the limit (5th accepted, 6th rejected, Resolved not counted, concurrent assignment at 4/5).
