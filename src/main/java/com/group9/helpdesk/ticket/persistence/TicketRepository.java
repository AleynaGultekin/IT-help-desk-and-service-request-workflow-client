package com.group9.helpdesk.ticket.persistence;

import com.group9.helpdesk.ticket.domain.Status;
import com.group9.helpdesk.ticket.domain.Ticket;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;

/** Stores tickets in PostgreSQL (HD-111, D12). */
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByStatus(Status status);

    List<Ticket> findByStatusIn(Set<Status> statuses);
}
