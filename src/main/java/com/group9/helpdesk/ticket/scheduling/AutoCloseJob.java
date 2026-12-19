package com.group9.helpdesk.ticket.scheduling;

import com.group9.helpdesk.ticket.domain.Status;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.persistence.TicketRepository;
import java.time.Clock;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Closes resolved tickets whose reopen window is over (T10, SR-26). */
@Component
public class AutoCloseJob {

    private final TicketRepository repository;
    private final Clock clock;

    public AutoCloseJob(TicketRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /** Every night at 02:00 UTC; each ticket is saved on its own, returns how many were closed. */
    @Scheduled(cron = "${helpdesk.auto-close.cron:0 0 2 * * *}", zone = "UTC")
    public int closeDueTickets() {
        int closed = 0;
        for (Ticket ticket : repository.findByStatus(Status.RESOLVED)) {
            if (!ticket.autoCloseIfDue(clock)) {
                continue;
            }
            try {
                repository.save(ticket);
                closed++;
            } catch (OptimisticLockingFailureException changedMeanwhile) {
                // Someone changed the ticket after it was loaded (@Version, HD-111):
                // skip it, the next run looks at it again.
            }
        }
        return closed;
    }
}
