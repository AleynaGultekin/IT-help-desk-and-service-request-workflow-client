package com.group9.helpdesk.ticket.persistence;

import com.group9.helpdesk.ticket.domain.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

/** Stores tickets in PostgreSQL (HD-111, D12). */
public interface TicketRepository extends JpaRepository<Ticket, Long> {
}
