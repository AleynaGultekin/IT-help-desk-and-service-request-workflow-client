package com.group9.helpdesk.ticket.service;

import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.persistence.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Loads tickets, calls the domain and stores the result (HD-120). */
@Service
@Transactional
public class TicketService {

    private final TicketRepository repository;

    public TicketService(TicketRepository repository) {
        this.repository = repository;
    }

    /** Stores a new ticket. */
    public Ticket create(Ticket ticket) {
        return repository.save(ticket);
    }

    /** Loads a ticket by id. */
    @Transactional(readOnly = true)
    public Ticket get(Long id) {
        return repository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
    }
}
