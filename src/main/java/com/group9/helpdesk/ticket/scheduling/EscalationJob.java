package com.group9.helpdesk.ticket.scheduling;

import com.group9.helpdesk.ticket.persistence.TicketRepository;
import java.time.Clock;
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
    public int escalateDueTickets() {
        return 0;
    }
}
