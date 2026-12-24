package com.group9.helpdesk.ticket.service;

import com.group9.helpdesk.ticket.domain.DeadlineCalculator;
import com.group9.helpdesk.ticket.domain.Role;
import com.group9.helpdesk.ticket.domain.Status;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.domain.TicketHistoryEntry;
import com.group9.helpdesk.ticket.domain.TransitionNotPermittedException;
import com.group9.helpdesk.ticket.persistence.TicketRepository;
import java.time.Clock;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Dashboard lists for the IT Unit Manager and technicians (HD-128, D18, SR-12, SR-23). */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private static final Set<Status> OPEN_STATUSES =
            EnumSet.of(Status.NEW, Status.ASSIGNED, Status.IN_PROGRESS, Status.ON_HOLD);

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
        if (userId == null) {
            throw new TransitionNotPermittedException("User ID is required to access the dashboard");
        }

        List<Ticket> visible = repository.findByStatusIn(OPEN_STATUSES).stream()
                .filter(ticket -> OPEN_STATUSES.contains(ticket.getStatus()))
                .filter(ticket -> role != Role.TECHNICIAN
                        || Objects.equals(ticket.getAssigneeId(), userId))
                .toList();

        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        List<DashboardTicket> open = visible.stream()
                .map(ticket -> toDashboardTicket(ticket, calculator))
                .toList();

        List<DashboardTicket> overdue = visible.stream()
                .filter(ticket -> ticket.isOverdue(clock))
                .map(ticket -> toDashboardTicket(ticket, calculator))
                .toList();

        List<DashboardTicket> escalated = visible.stream()
                .filter(Ticket::isEscalated)
                .map(ticket -> toDashboardTicket(ticket, calculator))
                .toList();

        return new Dashboard(open, overdue, escalated);
    }

    private DashboardTicket toDashboardTicket(Ticket ticket, DeadlineCalculator calculator) {
        Optional<TicketHistoryEntry> escalation =
                ticket.isEscalated() ? ticket.latestEscalation() : Optional.empty();
        return new DashboardTicket(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getStatus(),
                ticket.effectivePriority(),
                ticket.resolutionDeadline(calculator),
                escalation.map(TicketHistoryEntry::newValue).orElse(null),
                escalation.map(TicketHistoryEntry::changedAt).orElse(null));
    }
}
