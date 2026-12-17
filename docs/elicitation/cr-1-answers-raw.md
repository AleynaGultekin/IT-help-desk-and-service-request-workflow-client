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
