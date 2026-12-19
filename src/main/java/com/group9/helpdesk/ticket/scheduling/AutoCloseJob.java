package com.group9.helpdesk.ticket.scheduling;

import com.group9.helpdesk.ticket.domain.Status;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.persistence.TicketRepository;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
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

    /** Every night at 02:00 UTC; returns how many tickets were closed. */
    @Scheduled(cron = "${helpdesk.auto-close.cron:0 0 2 * * *}", zone = "UTC")
    public int closeDueTickets() {
        List<Ticket> closed = new ArrayList<>();
        for (Ticket ticket : repository.findByStatus(Status.RESOLVED)) {
            if (ticket.autoCloseIfDue(clock)) {
                closed.add(ticket);
            }
        }
        repository.saveAll(closed);
        return closed.size();
    }
}
