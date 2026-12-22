package com.group9.helpdesk.ticket.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import com.group9.helpdesk.TestcontainersConfiguration;
import com.group9.helpdesk.ticket.domain.Priority;
import com.group9.helpdesk.ticket.domain.Role;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.persistence.TicketRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

/** Escalation job against PostgreSQL in Testcontainers (SR-21, CR-1). */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@TestPropertySource(locations = "classpath:demo-users-test.properties")
class EscalationJobTest {

    private static final Clock CREATED = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC);

    @Autowired
    TicketRepository repository;

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void unansweredHighTicketIsEscalatedAndStoredByTheJob() {
        // Given: a High ticket created at 10:00, nobody assigned (first-response deadline 14:00)
        Long id = repository.saveAndFlush(highTicket()).getId();
        Clock jobClock = Clock.fixed(Instant.parse("2026-12-09T14:00:01Z"), ZoneOffset.UTC);

        // When: the job runs
        int escalated = new EscalationJob(repository, jobClock).escalateDueTickets();

        // Then: the job reports it and the database has the ticket as escalated
        assertThat(escalated).isEqualTo(1);
        assertThat(repository.findById(id).orElseThrow().isEscalated()).isTrue();
    }

    private Ticket highTicket() {
        Ticket ticket = Ticket.create("Network down in lab C-101", "No connection in the whole lab.",
                "Network", "ext. 2204", 1L, CREATED);
        ticket.changePriority(Priority.HIGH, 3L, Role.MANAGER, CREATED);
        return ticket;
    }
}
