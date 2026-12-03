# Elicitation 1 – Client Interview: Notes

| | |
| --- | --- |
| Project | Group 9 – IT Help Desk and Service Request Workflow (Topic 4) |
| Technique | Structured interview (simulated), conducted in writing via messaging |
| Date | 3 December 2026 |
| Interviewer | Sinem Tanrıver |
| Client role | IT Unit Manager of a university IT unit |
| Role-player | Sümeyye Nur Genç, Industrial Engineering student |
| Questions | `interview-1-questions.md` (40 questions) |
| Raw answers | `interview-1-answers-raw.md` (the interviewee's written answers, unedited) |

> **Note:** This is a simulated interview. There is no real client. The role-player answered as the IT Unit Manager of a university IT unit, based on a short role card. She did not see our project plan.

---

## 1. Summary of answers

| Topic | Questions | What the client said |
| --- | --- | --- |
| Current problems | Q1–Q5 | Requests come by e-mail, phone and walk-in. There is no single place to track them. E-mails are forgotten and nobody knows if someone is already working on a problem. Example: a student's internet problem was not answered and the student had to contact the unit again. Request volume is higher at the start of the semester. No exact numbers for requests or technicians. |
| Ticket creation | Q6–Q9 | Name, contact information, a short description and the problem type. Categories: network, account, hardware, software, e-mail, other. Staff should be able to open a ticket for someone else. Requesters may cancel, but if a technician has started, "we should check first". |
| Priority | Q10–Q12 | Users can say how urgent it is, but the IT unit decides. Four levels (Low, Medium, High, Critical) are enough. Priority can change later. |
| Assignment | Q13–Q16 | The manager assigns by skill and availability. Technicians should not pick tickets themselves. No fixed limit per technician, but the manager must see who is busy. If a technician is unavailable, someone else takes the ticket. |
| Status and resolution | Q17–Q21 | New, Assigned, In Progress, Resolved, Closed, and maybe On Hold. Technicians update their tickets; the manager can correct; users confirm the fix. The technician writes what the problem was and how it was fixed. Auto-close is acceptable, but only after "some time" (no number given). |
| Reopening | Q22–Q26 | Users should be able to reopen. Not sure about a fixed limit or a time window. If a problem keeps coming back, it should be investigated. After the limit, the user opens a new ticket and the old history stays visible. |
| Deadlines | Q27–Q31 | Both a first-response and a resolution target are needed, and they should depend on priority. Exact times are to be decided later. Unsure about nights and weekends. On Hold: waiting for the user is different from waiting for the IT unit. Overdue tickets must be easy to notice. |
| Dashboard | Q32–Q33 | Waiting, urgent and overdue tickets, and who is working on what. Statistics: completed, unresolved, average resolution time, technician workload. |
| Access, privacy, performance | Q34–Q37 | Students and staff submit and follow their requests. Technicians see their own tickets and the manager sees everything. Users must not see other people's requests. No passwords in tickets. Department secretaries, lecturers and university administration are affected. The system should stay fast with several users, but there are no figures. |
| Priorities | Q38–Q40 | (1) Submit and follow requests, (2) assign and track progress, (3) see delayed requests. Keep a history of who changed what. The client is available to review the requirements. |

## 2. Requirement candidates

| ID | Candidate | Source |
| --- | --- | --- |
| RC-1 | A requester shall be able to create a ticket with a title, description, category and contact information. | Q6, Q7 |
| RC-2 | Authorised staff shall be able to create a ticket on behalf of another person. | Q8 |
| RC-3 | A requester shall be able to see the status of their own tickets and shall not see other people's tickets. | Q34, Q36, Q38 |
| RC-4 | The requester shall be able to suggest an urgency; the manager shall set the final priority (Low, Medium, High, Critical). | Q10, Q11 |
| RC-5 | The manager shall be able to change a ticket's priority after creation. | Q12 |
| RC-6 | Only the manager shall assign or reassign a ticket to a technician. | Q13, Q14, Q16 |
| RC-7 | The system shall support the statuses New, Assigned, In Progress, On Hold, Resolved, Closed and Cancelled, and only allowed roles may change them. | Q17, Q18 |
| RC-8 | A technician shall write a resolution note before resolving a ticket. | Q19 |
| RC-9 | The requester shall be able to reopen a resolved ticket, within a limit. | Q22–Q24 |
| RC-10 | Each ticket shall have a first-response deadline and a resolution deadline that depend on its priority. | Q27, Q28 |
| RC-11 | The system shall mark tickets that pass their deadline as overdue and show them on the manager dashboard. | Q31, Q32 |
| RC-12 | The dashboard shall show open, overdue and high-priority tickets and the number of active tickets per technician. | Q32, Q33, Q15 |
| RC-13 | The system shall record every status and priority change with the user and the time. | Q39 |
| RC-14 | Ticket descriptions shall not be used for passwords, and only necessary personal data shall be collected. | Q36 |

## 3. Ambiguities and decisions

The client did not give exact rules for several points. We need testable rules, so the team proposes a decision for each and will confirm it with the client at the next meeting.

| # | Question | Client's answer | Proposed decision | Rationale | Status |
| --- | --- | --- | --- | --- | --- |
| D-1 | Q9 – Until when can a requester cancel? | Yes, but "check first" if work has started. | The requester can cancel only while the ticket is **New**. | Simple and testable; once a technician is involved, the manager decides. | To confirm |
| D-2 | Q10 – Who decides priority? | Users suggest; the IT unit decides. | The requester suggests an urgency; the **manager** sets the priority. | Matches the client; stops every ticket from being marked urgent. | Agreed |
| D-3 | Q20 – Who closes a ticket? | The user confirms; auto-close is acceptable after "some time". | The requester confirms closure; otherwise the system closes the ticket **7 days** after resolution. | The client wants a waiting period; 7 days gives users a full week. | To confirm (number) |
| D-4 | Q23, Q24 – Reopen limit and window | Not sure; recurring problems should be investigated. | A ticket can be reopened at most **2 times**, within **7 days** of resolution. After that, a new ticket is opened and linked to the old one. | Without a limit a ticket can stay open forever; the limit also forces recurring problems to be looked at. | To confirm |
| D-5 | Q25 – Does a manager's reopen count? | Not considered; depends on the reason. | Only the **requester** can reopen, so the question does not apply in v1. | Keeps the rule simple; revisit if the client asks for manager reopens. | To confirm |
| D-6 | Q29 – Nights and weekends | Unsure; depends on the real working schedule. | v1 uses **calendar hours**. A working-hours calendar is out of scope for v1. | Simpler to build and to test with a controlled clock. | Open – ask client |
| D-7 | Q30 – Deadlines during On Hold | Depends on the reason for waiting. | In v1 deadlines **do not stop** during On Hold. | The client has not decided; we will revisit this when the client decides. | Open – ask client |
| D-8 | Q15 – Limit per technician | No fixed number; must see who is busy. | **No limit** in v1; the dashboard shows active tickets per technician. | Matches the client's answer. | Agreed |
| D-9 | Q28 – Deadline times per priority | Exact times to be decided together. | The team will propose a table of times at the next meeting. | We need numbers before we can implement and test deadlines. | Open – ask client |

## 4. Open questions for the next client meeting

1. What first-response and resolution times do you want for each priority level? (D-9)
2. Should deadlines count nights and weekends, or only working hours? (D-6)
3. Should the resolution deadline stop while a ticket is On Hold, and does the reason for waiting matter? (D-7)
4. Do you agree with at most 2 reopens within 7 days of resolution? (D-4)
5. Is 7 days a good waiting period before automatic closing? (D-3)
6. Roughly how many requests and technicians do you have? (Q3, Q4 – needed for the performance requirement)
