package com.group9.helpdesk.ticket.service;

import com.group9.helpdesk.ticket.domain.DeadlineCalculator;
import com.group9.helpdesk.ticket.domain.Priority;
import com.group9.helpdesk.ticket.domain.Role;
import com.group9.helpdesk.ticket.domain.Status;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.domain.TransitionNotPermittedException;
import com.group9.helpdesk.ticket.persistence.TicketRepository;
import java.time.Clock;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Dashboard lists for the IT Unit Manager and technicians (HD-128, D18, SR-12, SR-23). */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final TicketRepository repository;
    private final Clock clock;

    public DashboardService(TicketRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public Dashboard forUser(Long userId, Role role) {
        if (role != Role.MANAGER && role != Role.TECHNICIAN) {
            throw new TransitionNotPermittedException("Only managers and technicians can access the dashboard");
        }

        List<Ticket> visible = repository.findAll().stream()
                .filter(ticket -> ticket.getStatus() != Status.RESOLVED
                        && ticket.getStatus() != Status.CLOSED
                        && ticket.getStatus() != Status.CANCELLED)
                .filter(ticket -> role != Role.TECHNICIAN
                        || Objects.equals(ticket.getAssigneeId(), userId))
                .toList();

        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        List<DashboardTicket> open = visible.stream()
                .map(ticket -> new DashboardTicket(
                        ticket.getId(),
                        ticket.getTitle(),
                        ticket.getStatus(),
                        ticket.getPriority() == null ? Priority.MEDIUM : ticket.getPriority(),
                        ticket.resolutionDeadline(calculator)))
                .toList();

        List<DashboardTicket> overdue = visible.stream()
                .filter(ticket -> ticket.isOverdue(clock))
                .map(ticket -> new DashboardTicket(
                        ticket.getId(),
                        ticket.getTitle(),
                        ticket.getStatus(),
                        ticket.getPriority() == null ? Priority.MEDIUM : ticket.getPriority(),
                        ticket.resolutionDeadline(calculator)))
                .toList();

        List<DashboardTicket> escalated = visible.stream()
                .filter(Ticket::isEscalated)
                .map(ticket -> new DashboardTicket(
                        ticket.getId(),
                        ticket.getTitle(),
                        ticket.getStatus(),
                        ticket.getPriority() == null ? Priority.MEDIUM : ticket.getPriority(),
                        ticket.resolutionDeadline(calculator)))
                .toList();

        return new Dashboard(open, overdue, escalated);
    }
}
