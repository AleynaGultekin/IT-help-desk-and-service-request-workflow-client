# Elicitation 1 – Client Interview: Question List

| | |
| --- | --- |
| Project | Group 9 – IT Help Desk and Service Request Workflow (Topic 4) |
| Technique | Structured interview (simulated) |
| Interviewer | Sinem Tanrıver |
| Client role | IT Unit Manager of a university IT unit |
| Role-player | Sümeyye Nur Genç, Industrial Engineering student |
| Planned date | 3 December 2026 |
| Planned duration | 30 minutes |

> **Note:** This is a simulated interview. There is no real client. The role-player answers as the IT Unit Manager of a university IT unit, based on a short role card. The role-player did not see our project plan before the interview.

Questions marked **(A)** check an ambiguity or a possible conflict on purpose. We will record each decision in the interview notes.

---

## 1. Current situation and problems

1. How do students and staff ask for IT help today (e-mail, phone, walk-in, a form)?
2. What are the three biggest problems with the current way of working?
3. Roughly how many requests does your unit receive in a normal week? And in a busy week, such as the start of the semester?
4. How many technicians work in your unit?
5. Can you describe a recent request that went badly? What went wrong?

## 2. Creating a ticket

6. What information must a requester give when they open a ticket?
7. Which request categories do you need (e.g. network, account/password, hardware, software, e-mail)?
8. Can a requester open a ticket for someone else?
9. Can a requester cancel a ticket? Until which point? **(A)**

## 3. Priority and classification

10. Who decides the priority of a ticket: the requester, the technician or you? **(A)**
11. How many priority levels do you need, and what does each level mean?
12. Can the priority change later? Who is allowed to change it?

## 4. Assignment

13. Who assigns a ticket to a technician?
14. Can a technician take a ticket by themselves, without being assigned?
15. Should there be a limit on how many open tickets one technician can have at the same time?
16. What should happen if a technician is absent and has open tickets?

## 5. Status changes and resolution

17. Which steps does a ticket go through, from opening to closing?
18. Who may change the status at each step (requester, technician, manager)?
19. When is a ticket "resolved"? What must the technician write or do before resolving it?
20. Who closes a ticket: the requester, the technician or the system automatically? **(A)**
21. Can a technician put a ticket on hold, for example while waiting for a spare part?

## 6. Reopening

22. If the requester is not happy with the solution, can they reopen the ticket?
23. How many times can a ticket be reopened? Why that number?
24. For how many days after resolution can it be reopened?
25. If the manager reopens a ticket, does that count toward the reopen limit? **(A)**
26. What should happen when the limit is reached (e.g. a new ticket, escalation to you)?

## 7. Deadlines and overdue tickets

27. Do you have target times for the first response and for the resolution?
28. Do these targets depend on priority? Can you give example times for each level?
29. Do you count only working hours or all hours (nights, weekends)? **(A)**
30. Should the time stop while a ticket is on hold? **(A)**
31. What should happen when a ticket becomes overdue? Who should be informed?

## 8. Dashboard and reporting

32. What do you want to see on the dashboard when you open it in the morning?
33. Which numbers help you most (open tickets, overdue tickets, tickets per technician)?
34. Who else should see the dashboard?

## 9. Users, access and other stakeholders

35. Who else is affected by help desk work but does not use the system (e.g. department secretaries, lecturers)?
36. Are there any rules about personal data in tickets (e.g. student numbers, passwords)?
37. How fast should the system respond? How many people may use it at the same time?

## 10. Priorities and closing

38. If we can deliver only three features in the first version, which three should they be?
39. Is there anything we did not ask that is important to you?
40. Can we contact you again next week to review our requirements?

---

## After the interview

Write the notes in `docs/elicitation/interview-1-notes.md`:

- date, duration and participants
- the answer to each question (short)
- requirement candidates (e.g. `RC-1: The system shall ...`) and the question each one came from
- decisions on the **(A)** questions: source, rationale and decision
- open questions for the next client meeting
