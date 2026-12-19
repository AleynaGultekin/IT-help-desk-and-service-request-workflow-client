package com.group9.helpdesk.ticket.scheduling;

import com.group9.helpdesk.ticket.persistence.TicketRepository;
import java.time.Clock;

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
        return 0;
    }
}
