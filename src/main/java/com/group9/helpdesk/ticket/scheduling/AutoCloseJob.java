package com.group9.helpdesk.ticket.scheduling;

import com.group9.helpdesk.ticket.domain.Status;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.persistence.TicketRepository;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

/** Closes resolved tickets whose reopen window is over (T10, SR-26). */
public class AutoCloseJob {

    private final TicketRepository repository;
    private final Clock clock;

    public AutoCloseJob(TicketRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /** Returns how many tickets were closed. */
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
