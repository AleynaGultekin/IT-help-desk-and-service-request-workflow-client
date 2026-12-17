# CR-1 – Client answers (raw)

> Simulated client: Sümeyye Nur Genç as IT Unit Manager. Answers received in writing on 17 Dec 2026 to the questions in `cr-1-questions.md`. Copied as received.

1. **Which priorities should be escalated?**
Only High and Critical priority tickets should be escalated. Medium and Low priority tickets should follow the normal workflow.

2. **When should a ticket be escalated?**
Both first-response and resolution deadlines should trigger escalation. Missing either deadline should be sufficient.

3. **Who receives the escalation?**
High priority tickets should be escalated to me as the IT Unit Manager. Critical priority tickets should be escalated to me and the responsible senior IT team member.

4. **Should an escalated ticket get its own status?**
No. The ticket should keep its current status, such as Open or In Progress. An additional "Escalated" flag should indicate that it has been escalated.

5. **Should the escalation be recorded in the ticket history?**
Yes. The system should record the escalation date and time, the reason, the missed deadline type, and the ticket priority. This information should remain in the ticket history.

6. **For a Critical ticket that misses its deadline again, should the system reassign it automatically?**
No automatic reassignment is needed. The system should notify me and suggest reassignment. I should make the final decision.

7. **When does an escalation end?**
An escalation should remain active until the ticket is resolved. If necessary, I should also be able to manually remove the escalation flag after reviewing the situation.

8. **Is a notification on the dashboard enough?**
Yes. A visible dashboard notification is sufficient for this project. It should clearly show the ticket ID, priority, escalation reason, and escalation time. E-mail integration is not required.

9. **If a ticket is On Hold, should it still be escalated?**
No. Tickets in On Hold status should not be escalated while waiting for a response from the requester. The escalation process should resume if the ticket becomes active again and its deadline is missed.

10. **Should escalation follow the same deadline boundary?**
Yes. A ticket should not be considered overdue exactly at its deadline. Escalation should occur only when the current time is strictly later than the deadline, even if it is only one second later.

## Clarifications (17 Dec 2026, answers to the follow-up on O1 – O3)

**O1 – Critical tickets and senior IT team member**
For now, Critical ticket escalations should be sent to the IT Unit Manager only. Since the system does not currently have a Senior IT Team Member role, I do not want a new role to be introduced just for this change. We can consider this in a future improvement.

**O2 – Ticket status**
By "Open", I mean any active ticket status in the existing workflow. Escalation should not change the ticket's current status. The ticket should retain its existing status and have a separate Escalated flag.

**O3 – On Hold and deadline behavior**
I agree that this needs to be addressed in CR-2. My expectation is that time spent in On Hold should not count toward the SLA deadline. When the ticket becomes active again, the remaining SLA time should continue. If the deadline has already passed according to the adjusted SLA time, the escalation policy should then be applied.

## Follow-up answers (17 Dec 2026, after Esra's review of HD-95)

Questions sent: (1) CR-2 – does the first-response deadline also pause while On Hold? (2) CR-1 – escalate once per missed deadline or repeatedly; does a manually removed flag come back? (3) CR-1 – does a reopened ticket get a new resolution deadline?

1. **CR-2 – On Hold:** Both the first-response and resolution deadlines should pause while a ticket is On Hold. Neither SLA timer should continue running while we are waiting for the requester.

2. **CR-1 – Escalation:** A ticket should be escalated only once for each missed deadline: once for the first-response deadline and once for the resolution deadline. It should not generate repeated escalations while remaining overdue. If I manually remove the escalation flag, the same missed deadline should not trigger another escalation. A new escalation should only occur if a different deadline is missed.

3. **CR-1 – Reopen:** When a resolved ticket is reopened, it should receive a new resolution deadline based on the reopening time. The original resolution deadline should remain in the ticket history for reference, but it should no longer apply to the reopened ticket.

I believe this approach will keep the escalation process clear and prevent duplicate notifications.
