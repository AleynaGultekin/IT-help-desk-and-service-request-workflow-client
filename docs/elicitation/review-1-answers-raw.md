# Requirements Review 1 – Client Answers (Raw)

| | |
| --- | --- |
| Date | 10 December 2026 |
| Client role | IT Unit Manager of a university IT unit |
| Role-player | Sümeyye Nur Genç, Industrial Engineering student |
| Reviewer of the answers | Sinem Tanrıver |
| Reviewed document | `docs/SRS.md` v0.2 (sections 5 and 6) |
| Method | Written review via messaging: 7 questions sent with a link to the SRS |
| Findings and decisions | `requirements-review-1.md` |

> **Note:** This is a simulated review. There is no real client. The role-player answered as the IT Unit Manager. The answers below are copied exactly as the role-player wrote them, without edits.

---

## Questions sent

1. Deadlines: Our plan says High = 4 h first response / 24 h resolution, Critical = 1 h / 8 h, Medium = 8 h / 72 h, Low = 24 h / 120 h. Our document analysis proposed High = 2 h, Critical = 30 min. Which values should the system use? Calendar hours or working hours?
2. Before the manager sets a priority (status New), which deadline applies? If the priority changes later, should deadlines be recalculated from creation time?
3. Does the first-response deadline count as met when a technician is assigned, or only when work starts (In Progress)?
4. Is "max 2 reopens, within 7 days of resolution" acceptable? Does a manager's reopen count toward the limit?
5. Can a requester cancel a ticket after it is Assigned?
6. Should Technicians see the dashboard, or only the IT Unit Manager?
7. Is anything missing, unrealistic or unclear in UR-1 – UR-6 or SR-1 – SR-12?

## Answers

**1. Deadlines**

I think we should stick to the original plan. High should be 4 hours, Critical 1 hour, Medium 8 hours, and Low 24 hours for the first response. For resolution, we should use 24, 8, 72, and 120 hours respectively. I prefer calendar hours because tickets may come in outside working hours too.

**2. Deadlines before priority assignment**

Until the manager sets a priority, we can use Medium as the default. If the priority changes later, the deadlines should be updated based on the ticket's creation time.

**3. First-response deadline**

I think assigning a technician should count as the first response. We shouldn't have to wait until the technician starts working on the ticket.

**4. Reopening limit**

Yes, two reopens within seven days sounds reasonable. A manager's reopen should count too. We should also keep a record of each reopening.

**5. Ticket cancellation**

Requesters should be able to cancel tickets only while they are New. After a technician is assigned, they should contact the manager to request cancellation.

**6. Dashboard access**

Technicians should have access to the dashboard as well, but they should only see their assigned tickets and related information. The manager should be able to see all tickets and the overall workload.

**7. Missing or unclear requirements**

Overall, the requirements look fine to me. I would just clarify a few things:

* What happens to deadlines when a ticket is put On Hold?
* What happens if a ticket's priority changes?
* Should users provide a reason when cancelling a ticket?
* Should reopening a ticket require a reason?
* What exactly can technicians see on the dashboard?

I think these small clarifications will make the system easier to use and avoid confusion later.
