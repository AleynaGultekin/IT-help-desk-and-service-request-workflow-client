package com.group9.helpdesk.ticket.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.group9.helpdesk.TestcontainersConfiguration;
import com.group9.helpdesk.ticket.domain.InvalidTicketInputException;
import com.group9.helpdesk.ticket.domain.InvalidTicketStateException;
import com.group9.helpdesk.ticket.domain.Status;
import com.group9.helpdesk.ticket.domain.Priority;
import com.group9.helpdesk.ticket.domain.Role;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.domain.TransitionNotPermittedException;
import com.group9.helpdesk.ticket.persistence.TicketRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.TestPropertySource;

/** TicketService against PostgreSQL in Testcontainers (HD-120). */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@TestPropertySource(locations = "classpath:demo-users-test.properties")
class TicketServiceTest {

    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-12-19T09:00:00Z"), ZoneOffset.UTC);

    @Autowired
    TicketService service;

    @Autowired
    TicketRepository repository;

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void createdTicketIsStoredAndLoadedById() {
        // Given: a new ticket from requester 1
        Ticket ticket = Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK);

        // When: the service creates it
        Ticket created = service.create(ticket);

        // Then: it has an id and can be loaded again by that id
        assertThat(created.getId()).isNotNull();
        assertThat(service.get(created.getId()))
                .usingRecursiveComparison()
                .isEqualTo(created);
    }

    @Test
    void unknownIdIsRejectedWithTicketNotFound() {
        // Given: no ticket with id 999 in the database
        // When / Then
        assertThatThrownBy(() -> service.get(999L))
                .isInstanceOf(TicketNotFoundException.class);
    }

    @Test
    void ticketWithoutRequesterIsRejected() {
        // Given: a ticket from a user who is not in the demo table (requesterId null)
        Ticket ticket = Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", null, CLOCK);

        // When / Then: fail closed - nothing is stored (HD-101 risk)
        assertThatThrownBy(() -> service.create(ticket))
                .isInstanceOf(TransitionNotPermittedException.class);
        assertThat(repository.count()).isZero();
    }

    @Test
    void assignIsStoredAndIncrementsTheVersion() {
        // Given: a stored ticket in version 0
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));

        // When: the manager assigns technician 2 with the version they saw
        service.assign(created.getId(), 2L, 0L);

        // Then: the assignment is in the database and the version moved on
        Ticket loaded = service.get(created.getId());
        assertThat(loaded.getAssigneeId()).isEqualTo(2L);
        assertThat(loaded.getVersion()).isEqualTo(1L);
    }

    @Test
    void secondManagerWithOutdatedVersionIsRejectedAndNothingChanges() {
        // Given: two managers loaded the ticket in version 0; the first assigns technician 2
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));
        service.assign(created.getId(), 2L, 0L);

        // When / Then: the second manager still sends version 0 (SR-20, scenario 3)
        assertThatThrownBy(() -> service.assign(created.getId(), 3L, 0L))
                .isInstanceOf(OptimisticLockingFailureException.class);
        Ticket loaded = service.get(created.getId());
        assertThat(loaded.getAssigneeId()).isEqualTo(2L);
        assertThat(loaded.getVersion()).isEqualTo(1L);
    }

    @Test
    void startIsStoredAndIncrementsTheVersion() {
        // Given: a ticket assigned to technician 2 (now version 1)
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));
        service.assign(created.getId(), 2L, 0L);

        // When: technician 2 starts work with the version they saw
        service.start(created.getId(), 2L, 1L);

        // Then: the ticket is in progress and the version moved on
        Ticket loaded = service.get(created.getId());
        assertThat(loaded.getStatus()).isEqualTo(Status.IN_PROGRESS);
        assertThat(loaded.getVersion()).isEqualTo(2L);
    }

    @Test
    void resolveIsStoredWithTheNoteAndIncrementsTheVersion() {
        // Given: a ticket in progress with technician 2 (now version 2)
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));
        service.assign(created.getId(), 2L, 0L);
        service.start(created.getId(), 2L, 1L);

        // When: technician 2 resolves it
        service.resolve(created.getId(), 2L, "Replaced the lamp and tested it.", "Hardware", 2L);

        // Then: the resolution is stored and the version moved on
        Ticket loaded = service.get(created.getId());
        assertThat(loaded.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(loaded.getResolutionNote()).isEqualTo("Replaced the lamp and tested it.");
        assertThat(loaded.getVersion()).isEqualTo(3L);
    }

    @Test
    void reopenIsStoredAndCountedAndIncrementsTheVersion() {
        // Given: a ticket resolved by technician 2 (now version 3)
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));
        service.assign(created.getId(), 2L, 0L);
        service.start(created.getId(), 2L, 1L);
        service.resolve(created.getId(), 2L, "Replaced the lamp and tested it.", "Hardware", 2L);

        // When: requester 1 reopens it
        service.reopen(created.getId(), 1L, Role.REQUESTER, "The projector still does not turn on.", 3L);

        // Then: the reopen is counted and the version moved on
        Ticket loaded = service.get(created.getId());
        assertThat(loaded.getReopenCount()).isEqualTo(1);
        assertThat(loaded.getVersion()).isEqualTo(4L);
    }

    @Test
    void priorityChangeIsStoredAndIncrementsTheVersion() {
        // Given: a new ticket in version 0
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));

        // When: manager 3 sets HIGH
        service.changePriority(created.getId(), Priority.HIGH, 3L, Role.MANAGER, 0L);

        // Then: the priority is stored and the version moved on
        Ticket loaded = service.get(created.getId());
        assertThat(loaded.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(loaded.getVersion()).isEqualTo(1L);
    }

    @Test
    void holdIsStoredAndIncrementsTheVersion() {
        // Given: a ticket in progress with technician 2 (now version 2)
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));
        service.assign(created.getId(), 2L, 0L);
        service.start(created.getId(), 2L, 1L);

        // When: technician 2 puts it on hold
        service.hold(created.getId(), 2L, "Waiting for a spare part.", 2L);

        // Then: the ticket is on hold and the version moved on
        Ticket loaded = service.get(created.getId());
        assertThat(loaded.getStatus()).isEqualTo(Status.ON_HOLD);
        assertThat(loaded.getVersion()).isEqualTo(3L);
    }

    @Test
    void resumeIsStoredAndIncrementsTheVersion() {
        // Given: a ticket on hold with technician 2 (now version 3)
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));
        service.assign(created.getId(), 2L, 0L);
        service.start(created.getId(), 2L, 1L);
        service.hold(created.getId(), 2L, "Waiting for a spare part.", 2L);

        // When: technician 2 resumes work
        service.resume(created.getId(), 2L, 3L);

        // Then: the ticket is in progress again and the version moved on
        Ticket loaded = service.get(created.getId());
        assertThat(loaded.getStatus()).isEqualTo(Status.IN_PROGRESS);
        assertThat(loaded.getVersion()).isEqualTo(4L);
    }

    @Test
    void anotherTechnicianCannotPutTheTicketOnHoldAndNothingChanges() {
        // Given: a ticket in progress with technician 2 (now version 2)
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));
        service.assign(created.getId(), 2L, 0L);
        service.start(created.getId(), 2L, 1L);

        // When / Then: technician 7 tries to put it on hold (SR-19, domain check from HD-123)
        assertThatThrownBy(() -> service.hold(created.getId(), 7L, "Waiting for a spare part.", 2L))
                .isInstanceOf(TransitionNotPermittedException.class);
        Ticket loaded = service.get(created.getId());
        assertThat(loaded.getStatus()).isEqualTo(Status.IN_PROGRESS);
        assertThat(loaded.getVersion()).isEqualTo(2L);
    }

    @Test
    void anotherTechnicianCannotStartTheTicketAndNothingChanges() {
        // Given: a ticket assigned to technician 2 (now version 1)
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));
        service.assign(created.getId(), 2L, 0L);

        // When / Then: technician 7 tries to start work (SR-19)
        assertThatThrownBy(() -> service.start(created.getId(), 7L, 1L))
                .isInstanceOf(TransitionNotPermittedException.class);
        Ticket loaded = service.get(created.getId());
        assertThat(loaded.getStatus()).isEqualTo(Status.ASSIGNED);
        assertThat(loaded.getVersion()).isEqualTo(1L);
    }

    @Test
    void requesterCannotReadAnotherRequestersTicket() {
        // Given: a ticket created by requester 5
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 5L, CLOCK));

        // When / Then: requester 1 tries to read it (SR-4)
        assertThatThrownBy(() -> service.getFor(created.getId(), 1L, Role.REQUESTER))
                .isInstanceOf(TransitionNotPermittedException.class);
    }

    @Test
    void requesterReadsOwnTicket() {
        // Guard: requester 1 reads the ticket created by requester 1 (SR-3)
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));

        assertThat(service.getFor(created.getId(), 1L, Role.REQUESTER).getId()).isEqualTo(created.getId());
    }

    @Test
    void managerReadsAnotherRequestersTicket() {
        // Guard: technicians and managers keep reading all tickets
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 5L, CLOCK));

        assertThat(service.getFor(created.getId(), 3L, Role.MANAGER).getId()).isEqualTo(created.getId());
    }

    @Test
    void userWithoutARoleCannotReadATicket() {
        // Given: a ticket created by requester 1
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));

        // When / Then: a login without a role is rejected (fail closed)
        assertThatThrownBy(() -> service.getFor(created.getId(), 1L, null))
                .isInstanceOf(TransitionNotPermittedException.class);
    }

    @Test
    void assigningToARequesterIsRejectedAndNothingChanges() {
        // Given: a stored New ticket in version 0
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));

        // When / Then: the manager assigns it to the requester (id 1), who is not a technician (SR-7, SR-8)
        assertThatThrownBy(() -> service.assign(created.getId(), 1L, 0L))
                .isInstanceOf(InvalidTicketInputException.class);
        Ticket loaded = service.get(created.getId());
        assertThat(loaded.getStatus()).isEqualTo(Status.NEW);
        assertThat(loaded.getAssigneeId()).isNull();
        assertThat(loaded.getVersion()).isZero();
    }

    @Test
    void reassigningToANonTechnicianIsRejectedAndTheOldAssigneeStays() {
        // Given: a ticket assigned to technician 2 (version 1)
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));
        service.assign(created.getId(), 2L, 0L);

        // When / Then: the manager reassigns it to himself (id 3), who is not a technician (SR-7)
        assertThatThrownBy(() -> service.assign(created.getId(), 3L, 1L))
                .isInstanceOf(InvalidTicketInputException.class);
        Ticket loaded = service.get(created.getId());
        assertThat(loaded.getStatus()).isEqualTo(Status.ASSIGNED);
        assertThat(loaded.getAssigneeId()).isEqualTo(2L);
        assertThat(loaded.getVersion()).isEqualTo(1L);
    }

    @Test
    void assigningAResolvedTicketToARequesterGivesTheStateErrorFirst() {
        // Given: a ticket resolved by technician 2 (version 3)
        Ticket created = service.create(Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK));
        service.assign(created.getId(), 2L, 0L);
        service.start(created.getId(), 2L, 1L);
        service.resolve(created.getId(), 2L, "Replaced the lamp and tested it.", "Hardware", 2L);

        // When / Then: assigning it to the requester is invalid for the status first (SR-8: 409 before 400)
        assertThatThrownBy(() -> service.assign(created.getId(), 1L, 3L))
                .isInstanceOf(InvalidTicketStateException.class);
        Ticket loaded = service.get(created.getId());
        assertThat(loaded.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(loaded.getAssigneeId()).isEqualTo(2L);
        assertThat(loaded.getVersion()).isEqualTo(3L);
    }
}
