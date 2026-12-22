package com.group9.helpdesk.ticket.scheduling;

import com.group9.helpdesk.ticket.domain.Status;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.persistence.TicketRepository;
import java.time.Clock;
import java.util.Set;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Checks open tickets regularly and stores new escalations (SR-21, CR-1). */
@Component
public class EscalationJob {

    private final TicketRepository repository;
    private final Clock clock;

    public EscalationJob(TicketRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /** Returns how many tickets got a new escalation. */
    @Scheduled(cron = "${helpdesk.escalation.cron:0 */5 * * * *}")
    public int escalateDueTickets() {
        int escalated = 0;
        for (Ticket ticket : repository.findByStatusIn(Set.of(
                Status.NEW,
                Status.ASSIGNED,
                Status.IN_PROGRESS))) {

            int before = ticket.getHistory().size();
            ticket.checkEscalation(clock);

            if (ticket.getHistory().size() == before) {
                continue;
            }

            try {
                repository.save(ticket);
                escalated++;
            } catch (OptimisticLockingFailureException changedMeanwhile) {
                // someone changed the ticket after it was loaded (@Version): skip, the next run checks it again
            }
        }
        return escalated;
    }
}
