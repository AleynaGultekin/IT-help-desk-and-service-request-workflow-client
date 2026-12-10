# Elicitation 2 – Document Analysis: University IT Service Levels

| | |
| --- | --- |
| Project | Group 9 – IT Help Desk and Service Request Workflow (Topic 4) |
| Technique | Document analysis (published university IT service level and ticket policy pages) |
| Analyst | Sinem Tanrıver |
| Date accessed | 3 December 2026 |
| Jira | HD-20 |

> **Purpose:** Interview 1 left several rules open (deadline times, working vs calendar hours, On Hold, reopen window, auto-close). Real universities already publish rules for these. We use them to propose concrete values and to check our current assumptions. Nothing here is final until the client confirms it.

## 1. Sources

| ID | University | Document | What it covers |
| --- | --- | --- | --- |
| S1 | Manchester Metropolitan University (UK) | IT service levels – <https://www.mmu.ac.uk/about-us/professional-services/itd/about/services/service-levels> | Priority matrix (impact × service criticality), response and resolution targets P1–P5, service request levels |
| S2 | Cornell University (US) | TeamDynamix ticket statuses – <https://tdx.cornell.edu/TDClient/189/Portal/KB/ArticleDet?ID=7714> | Status list, which statuses pause the SLA clock, auto-close, reopening |
| S3 | University of Wisconsin–Madison (US) | WiscIT – Reopening an incident – <https://kb.wisc.edu/wiscit/164383> | Reopen rules, auto-close, reason on reopen |
| S4 | Saint Louis University (US) | ITS response times by priority – <https://ask.slu.edu/TDClient/30/Portal/KB/Article/273/ITS-Response-Times-Based-On-Prioritization> | Four priority levels with response and resolution times |
| S5 | Ohio University (US) | Automatic ticket closure – <https://www.ohio.edu/oit/initiatives/completed/teamdynamix/automatic-ticket-closure> | Resolved tickets close after seven days |
| S6 | Western University of Health Sciences, University of Michigan, University of Alabama in Huntsville (US) | Published IT SLA pages | Targets counted in business hours only |

## 2. Findings (summarised in our own words)

**Priority**
- S1: The service desk sets the priority from a matrix of impact (how many users are affected) and how critical the service is. Five levels, P1–P5.
- S4: Four levels (Emergency, High, Medium, Low), each with its own response and resolution time.

**Response and resolution targets**
- S1: P1 15 min / 2 h, P2 30 min / 4 h, P3 2 h / 1 day, P4 1 day / 3 days, P5 2 days / 5 days.
- S4: Emergency 15 min / 2 h, High 30 min / 4 h, Medium 4 h / 3 days, Low 1 day / 5 days.
- S1 defines "response" as the time until the ticket is assigned to a technician. S2 counts a ticket as responded to when it first enters an in-process status.

**Working hours**
- S6: Several universities count targets only within business hours (for example 8:00–17:00, Monday–Friday, without holidays). A response due at the end of the day can roll over to the next morning.

**On Hold**
- S2: "Waiting on customer", "On Hold" and "Scheduled" pause both the response and the resolution clock. Waiting for an external vendor does **not** pause the clock. S2 also warns that On Hold must not be used just to stop the clock.

**Auto-close and reopening**
- S2 and S5: A resolved ticket closes automatically after 7 days.
- S3: Auto-close after 10 business days in Resolved.
- S3: A ticket can be reopened only from Resolved; once Closed it cannot be reopened. Reopening requires a reason, clears the resolution field and keeps the old resolution in the history.
- S2: Reopening is possible within 7 days.
- None of the sources limits **how many times** a ticket can be reopened.

**Other statuses**
- S2: "Cancelled" is used when the requester withdraws the ticket, or for duplicates and spam. "Reassigned" is used when the ticket moves to another person or group.

## 3. Rule candidates

| ID | Rule candidate | Sources | Fits our current rules? |
| --- | --- | --- | --- |
| DR-1 | The manager sets the priority; the requester only suggests urgency. | S1, S4 | Yes – confirms interview decision D-2 |
| DR-2 | Each priority has a first-response target and a resolution target. | S1, S4 | Yes – confirms RC-10; gives values for D-9 (see section 4) |
| DR-3 | The first-response deadline is met when a technician is assigned / the ticket first leaves New. | S1, S2 | New – needed so the response deadline is testable |
| DR-4 | A resolved ticket closes automatically after 7 days without a reopen or confirmation. | S2, S5 (S3 uses 10 business days) | Yes – supports D-3 (7 days) |
| DR-5 | A ticket can be reopened only from Resolved; Closed and Cancelled tickets cannot be reopened. | S2, S3 | Yes – matches T12 and T13 in the transition table |
| DR-6 | Reopening requires a short reason; the old resolution note stays in the ticket history. | S3 | New requirement candidate |
| DR-7 | While a ticket is waiting for the requester, the deadline clock pauses; waiting for an external vendor does not pause it. | S2 | **Conflict** with D-7 (no pause in v1). Keep v1 as decided; record as a likely change request (CR-2). |
| DR-8 | Deadlines are counted in business hours only. | S6 | **Conflict** with D-6 (calendar hours in v1). Calendar hours stay for v1; business hours are deferred. |
| DR-9 | A Cancelled status covers withdrawn and duplicate tickets. | S2 | Yes – matches T2 |

**No source supports a fixed reopen limit.** Our "at most 2 reopens" rule (P3) is a team assumption, not common practice. We must say this clearly to the client (open question 6 in the transition table).

## 4. Proposed deadline table for the client meeting (D-9)

Based on S1 and S4, adapted to our four priority levels. Calendar hours, as decided in D-6.

| Priority | First response | Resolution |
| --- | --- | --- |
| Critical | 30 minutes | 4 hours |
| High | 2 hours | 24 hours |
| Medium | 8 hours | 3 days |
| Low | 24 hours | 5 days |

Status: **superseded.** In requirements review 1 (10 Dec 2026) the client chose the project plan values instead: Critical 1 h / 8 h, High 4 h / 24 h, Medium 8 h / 72 h, Low 24 h / 120 h (SRS SR-15).

## 5. Questions for the next client meeting

1. Do you accept the deadline table in section 4?
2. Should deadlines count only working hours (as many universities do) or all hours (our v1 assumption)?
3. Should the deadline clock pause while we wait for the requester? What about waiting for a part from a vendor?
4. None of the universities we checked limits the number of reopens. Do you still want a limit of 2?
5. Should the requester give a reason when reopening a ticket?
