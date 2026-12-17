# CR-1 – Questions for the client (IT Unit Manager role-player)

> Simulated client: Sümeyye Nur Genç as IT Unit Manager. Change challenge from the assignment: "add a priority-based escalation policy". Answers go to `cr-1-answers-raw.md`; decisions to `docs/change-requests/CR-1-impact.md` and the change log.

1. Which priorities should be escalated – only High and Critical, or all priorities?
2. When should a ticket be escalated: when the first-response deadline is missed, the resolution deadline, or both?
3. Who receives the escalation – always you (the IT Unit Manager), or someone else for Critical tickets?
4. Should an escalated ticket get its own status, or keep its status (e.g. In Progress) with an "escalated" flag?
5. Should the escalation be recorded in the ticket history (time and reason)?
6. For a Critical ticket that misses its deadline again, should the system reassign it automatically, or only suggest reassignment to you?
7. When does an escalation end – when the ticket gets a response, is resolved, or when you remove the flag?
8. Is a notification on the dashboard enough, or do you need something else? (E-mail integration is out of scope for this project.)
9. If a ticket is On Hold (waiting for the requester), should it still be escalated?
10. Exactly at the deadline the ticket is not overdue; 1 second later it is. Should escalation follow the same boundary?
