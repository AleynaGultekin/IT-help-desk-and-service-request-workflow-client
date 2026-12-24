package com.group9.helpdesk.ticket.service;

import com.group9.helpdesk.ticket.domain.InvalidTicketInputException;
import com.group9.helpdesk.ticket.domain.Priority;
import com.group9.helpdesk.ticket.domain.Role;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.domain.TransitionNotPermittedException;
import com.group9.helpdesk.ticket.persistence.TicketRepository;
import java.time.Clock;
import java.util.Objects;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Loads tickets, calls the domain and stores the result (HD-120). */
@Service
@Transactional
public class TicketService {

    private final TicketRepository repository;
    private final Clock clock;
    private final TechnicianDirectory technicians;

    public TicketService(TicketRepository repository, Clock clock, TechnicianDirectory technicians) {
        this.repository = repository;
        this.clock = clock;
        this.technicians = technicians;
    }

    /** Stores a new ticket. A ticket without a known requester is rejected (fail closed, HD-101 risk). */
    public Ticket create(Ticket ticket) {
        if (ticket.getRequesterId() == null) {
            throw new TransitionNotPermittedException("Only a known requester can create a ticket.");
        }
        return repository.save(ticket);
    }

    /** Loads a ticket by id. */
    @Transactional(readOnly = true)
    public Ticket get(Long id) {
        return repository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
    }

    /** Assigns a technician without the manager id (changedBy = null for a reassignment from On Hold). Not for HTTP requests – the controller uses the overload with the manager id (HD-167). Version: SR-20, HD-121. */
    public Ticket assign(Long id, Long technicianId, long version) {
        return assign(id, technicianId, null, version);
    }

    /** DEF-9 (HD-167): managerId is the logged-in manager; it becomes changedBy of the On Hold reassignment entry. */
    public Ticket assign(Long id, Long technicianId, Long managerId, long version) {
        Ticket ticket = repository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
        requireVersion(ticket, version);
        ticket.assign(technicianId, managerId, clock);
        if (technicianId != null && !technicians.isTechnician(technicianId)) {
            throw new InvalidTicketInputException("Only a user with the Technician role can be assigned (SR-7).");
        }
        return repository.saveAndFlush(ticket);
    }

    /** The assigned technician starts work (HD-121). */
    public Ticket start(Long id, Long technicianId, long version) {
        Ticket ticket = repository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
        requireVersion(ticket, version);
        ticket.start(technicianId);
        return repository.saveAndFlush(ticket);
    }

    /** The assigned technician resolves with a note and a category (HD-121). */
    public Ticket resolve(Long id, Long technicianId, String note, String resolutionCategory, long version) {
        Ticket ticket = repository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
        requireVersion(ticket, version);
        ticket.resolve(technicianId, note, resolutionCategory, clock);
        return repository.saveAndFlush(ticket);
    }

    /** The requester or a manager reopens a resolved ticket; the domain checks owner and limit (HD-121). */
    public Ticket reopen(Long id, Long userId, Role role, String reason, long version) {
        Ticket ticket = repository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
        requireVersion(ticket, version);
        ticket.reopen(userId, role, reason, clock);
        return repository.saveAndFlush(ticket);
    }

    /** Only a manager sets the priority; the domain checks the role again (HD-121). */
    public Ticket changePriority(Long id, Priority priority, Long userId, Role role, long version) {
        Ticket ticket = repository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
        requireVersion(ticket, version);
        ticket.changePriority(priority, userId, role, clock);
        return repository.saveAndFlush(ticket);
    }

    /** The assigned technician puts the ticket on hold with a reason (HD-134). */
    public Ticket hold(Long id, Long technicianId, String reason, long version) {
        Ticket ticket = repository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
        requireVersion(ticket, version);
        ticket.hold(technicianId, reason, clock);
        return repository.saveAndFlush(ticket);
    }

    /** The assigned technician resumes work on a ticket on hold (HD-134). */
    public Ticket resume(Long id, Long technicianId, long version) {
        Ticket ticket = repository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
        requireVersion(ticket, version);
        ticket.resume(technicianId, clock);
        return repository.saveAndFlush(ticket);
    }

    /** A requester may read only own tickets; technicians and managers read all (SR-3, SR-4, HD-142). */
    @Transactional(readOnly = true)
    public Ticket getFor(Long id, Long userId, Role role) {
        Ticket ticket = get(id);
        if (role == null) {
            throw new TransitionNotPermittedException("The login has no role.");
        }
        if (role == Role.REQUESTER && !Objects.equals(ticket.getRequesterId(), userId)) {
            throw new TransitionNotPermittedException("A requester can only view own tickets.");
        }
        return ticket;
    }

    /** SR-20: the client must send the version it last saw; an outdated one changes nothing. */
    private static void requireVersion(Ticket ticket, long version) {
        if (ticket.getVersion() != version) {
            throw new OptimisticLockingFailureException("Ticket " + ticket.getId()
                    + " was changed by someone else; reload it and try again.");
        }
    }
}
