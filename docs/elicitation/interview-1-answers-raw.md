# Elicitation 1 – Client Interview: Raw Answers

| | |
| --- | --- |
| Date | 3 December 2026 |
| Client role | IT Unit Manager of a university IT unit |
| Role-player | Sümeyye Nur Genç, Industrial Engineering student |
| Interviewer | Sinem Tanrıver |
| Method | Structured interview, answered in writing via messaging |
| Summary and decisions | `interview-1-notes.md` |

> **Note:** This is a simulated interview. There is no real client. The role-player answered as the IT Unit Manager of a university IT unit. The answers below are copied exactly as the role-player wrote them, without edits.

---

# IT HELP DESK – STAKEHOLDER INTERVIEW

## 1. Current Situation and Problems

**1. How do you currently receive IT support requests?**

Mostly through email or phone. Sometimes students or staff just come to our office and tell us about their problems.

**2. What are the biggest problems with this process?**

The main problem is that everything is handled separately. We sometimes forget an email or don't know if someone else is already working on the same problem.

**3. Approximately how many requests do you receive per week?**

It depends on the time of the year. At the beginning of the semester, there are definitely more requests. I can't give an exact number.

**4. How many technicians work in your department?**

We have a small technical team. The number of people available can change depending on the situation.

**5. Can you give an example of a problem with the current process?**

For example, a student sends an email about an internet problem. If we are busy, that email might stay unanswered for a while. The student then has to contact us again.

## 2. Ticket Creation and Classification

**6. What information should users provide when creating a ticket?**

Their name, contact information, and a short explanation of the problem should be enough. It would also help to know what kind of problem they have.

**7. Which categories should be available?**

Network problems, account issues, hardware, software, email problems, and maybe an Other category.

**8. Should staff be able to create tickets on behalf of users?**

Yes, I think that would be useful. Not everyone may be able to use the system easily, so staff should be able to help.

**9. Should users be able to cancel their tickets?**

I think so, especially if they solve the problem themselves. But if a technician has already started working on it, we should probably check first.

## 3. Priority and Assignment

**10. Who should decide the priority of a ticket?**

Users can tell us how urgent the problem is, but we should make the final decision. Sometimes people consider every problem urgent.

**11. Which priority levels should be available?**

Low, Medium, High, and Critical sound reasonable. We don't need too many different levels.

**12. Can the priority be changed later?**

Yes, of course. Sometimes we don't understand how serious a problem is until we look into it.

**13. How should tickets be assigned to technicians?**

The manager should assign them according to who knows how to solve the problem and who is available at that moment.

**14. Should technicians choose tickets themselves?**

I'm not sure that would work very well. It might be better if one person is responsible for assignments.

**15. Should there be a limit on active tickets per technician?**

I haven't really thought about a specific number. Some problems take five minutes, while others can take hours. We should be able to see who is already busy before assigning another task.

**16. What happens if a technician is unavailable?**

Someone else should take over the ticket. We shouldn't leave a request waiting just because one person is unavailable.

## 4. Ticket Status and Workflow

**17. Which statuses should a ticket have?**

At least New, Assigned, In Progress, Resolved, and Closed. We might also need something like On Hold for situations where we are waiting for something.

**18. Who should be allowed to change ticket statuses?**

Technicians should update the tickets they are working on. The manager should be able to make changes when necessary. Users should also be able to confirm whether the problem is solved.

**19. What should a technician do when resolving a ticket?**

They should write down what the problem was and how they fixed it. Otherwise, if the same problem happens again, we have to start from the beginning.

**20. Should tickets be closed automatically if users do not respond?**

Maybe, but I wouldn't want a ticket to close immediately just because the user didn't see a notification. We need to give them some time. I'm not sure exactly how long.

**21. When should a ticket be moved to On Hold?**

When we cannot continue working on it. For example, if we need more information from the user or have to wait for a part.

**22. Should users be able to reopen resolved tickets?**

Yes. Sometimes we think we have fixed something, but the user may still have the same problem.

**23. How many times should a ticket be reopened?**

I don't know if there should be a strict limit. If the same problem keeps coming back, we should probably investigate it instead of just closing and reopening the ticket.

**24. Should there be a time limit for reopening a ticket?**

That might make sense, but I can't say what the right period would be. We would need to see how the process works.

**25. Should a manager reopening a ticket count toward the reopening limit?**

I haven't considered that before. It depends on why the manager is reopening it. We can decide this when we define the rules.

**26. What happens if a ticket cannot be reopened?**

The user could create another ticket. But we should still be able to see the previous request and its history.

## 5. Deadlines and SLA

**27. Should the system have response and resolution deadlines?**

Yes, definitely. It is important to know whether someone has responded to a request and how long it takes to solve it.

**28. Should deadlines depend on ticket priority?**

Yes, I think so. A problem affecting many people should be handled before a small issue affecting only one person. We can decide the exact times later.

**29. Should deadlines continue during nights and weekends?**

That's a difficult one. Our working hours are not the same as 24-hour support. I think we should consider our actual working schedule before deciding.

**30. What should happen to deadlines when a ticket is On Hold?**

It depends on why the ticket is waiting. If we are waiting for the user, that's different from waiting for something on our side. I don't think we should treat both situations exactly the same.

**31. How should the system show overdue tickets?**

They should be easy to notice. The manager should be able to see which requests have been waiting too long.

## 6. Dashboard and Reporting

**32. What should be displayed on the manager dashboard?**

I would like to see how many requests are waiting, which ones are urgent, which ones are overdue, and who is currently working on what.

**33. Which statistics would be useful?**

The number of completed requests, unresolved requests, average time to solve a problem, and the workload of technicians would be useful.

## 7. Users, Security, and Performance

**34. Who should be able to access the system?**

Students and staff should be able to submit requests. Technicians should see the tickets assigned to them, and the manager should have an overall view.

**35. Are there other stakeholders who may be affected?**

Yes, department secretaries and lecturers may also need to contact the IT department. University administration may be interested in the reports as well.

**36. Are there any security or privacy requirements?**

We should not collect unnecessary personal information. Also, users should not be able to see other people's private requests. Passwords should never be written in ticket descriptions.

**37. Do you have any performance expectations?**

It should be easy to use and shouldn't become slow when several people are using it. I don't have any technical figures to suggest.

## 8. Priorities and Final Comments

**38. Which three features are most important for the first version?**

First, users should be able to submit and follow their requests. Second, we need to assign requests to technicians and track their progress. Third, we should be able to see delayed requests.

**39. Should the system keep a history of ticket activities?**

Yes, that would be helpful. If someone asks what happened to a request, we should be able to check its previous updates and see who handled it.

**40. Would you be available to review the requirements and provide feedback?**

Yes, we can look at them together. There may be things we haven't thought about yet, so reviewing them would be useful.