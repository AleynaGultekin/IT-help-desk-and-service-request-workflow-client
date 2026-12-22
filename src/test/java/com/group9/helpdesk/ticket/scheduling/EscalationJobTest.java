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
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.config.CronTask;
import org.springframework.scheduling.config.ScheduledTaskHolder;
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

    @Test
    void ticketIsNotEscalatedExactlyAtTheDeadline() {
        // Given: the same High ticket, first-response deadline 14:00 (AC2, SR-21)
        Long id = repository.saveAndFlush(highTicket()).getId();
        Clock jobClock = Clock.fixed(Instant.parse("2026-12-09T14:00:00Z"), ZoneOffset.UTC);

        // When: the job runs exactly at the deadline
        int escalated = new EscalationJob(repository, jobClock).escalateDueTickets();

        // Then: nothing is escalated yet
        assertThat(escalated).isEqualTo(0);
        assertThat(repository.findById(id).orElseThrow().isEscalated()).isFalse();
    }

    @Test
    void mediumTicketAndOnHoldHighTicketAreNotEscalated() {
        // Given: a Medium ticket and a High ticket on hold, both long past their deadlines (AC3, E1, E8)
        Ticket medium = Ticket.create("Printer is offline", "Printer in B-204.", "Hardware", "ext. 2204", 1L, CREATED);
        medium.changePriority(Priority.MEDIUM, 3L, Role.MANAGER, CREATED);
        Ticket onHold = highTicket();
        onHold.assign(2L, CREATED);
        onHold.start(2L);
        onHold.hold(2L, "Waiting for a spare part.", CREATED);
        Long mediumId = repository.saveAndFlush(medium).getId();
        Long onHoldId = repository.saveAndFlush(onHold).getId();
        Clock jobClock = Clock.fixed(Instant.parse("2026-12-11T10:00:00Z"), ZoneOffset.UTC);

        // When: the job runs two days later
        int escalated = new EscalationJob(repository, jobClock).escalateDueTickets();

        // Then: neither is escalated
        assertThat(escalated).isEqualTo(0);
        assertThat(repository.findById(mediumId).orElseThrow().isEscalated()).isFalse();
        assertThat(repository.findById(onHoldId).orElseThrow().isEscalated()).isFalse();
    }

    @Test
    void secondRunDoesNotAddASecondEscalation() {
        // Given: a High ticket the job already escalated at 14:00:01 (AC4, A8)
        Long id = repository.saveAndFlush(highTicket()).getId();
        Clock jobClock = Clock.fixed(Instant.parse("2026-12-09T14:00:01Z"), ZoneOffset.UTC);
        new EscalationJob(repository, jobClock).escalateDueTickets();

        // When: the job runs again five minutes later
        int secondRun = new EscalationJob(repository, Clock.fixed(Instant.parse("2026-12-09T14:05:01Z"), ZoneOffset.UTC))
                .escalateDueTickets();

        // Then: nothing new, and the history holds one escalation entry
        assertThat(secondRun).isEqualTo(0);
        assertThat(repository.findById(id).orElseThrow().getHistory().stream()
                .filter(entry -> "escalation".equals(entry.fieldName())).count()).isEqualTo(1L);
    }


    @Autowired
    ApplicationContext context;

    @Test
    void jobIsScheduledByTheApplication() {
        // When: the application has started (AC5)
        List<String> cronOfTheJob = context.getBeansOfType(ScheduledTaskHolder.class).values().stream()
                .flatMap(holder -> holder.getScheduledTasks().stream())
                .map(scheduled -> scheduled.getTask())
                .filter(CronTask.class::isInstance)
                .map(CronTask.class::cast)
                .filter(task -> task.getRunnable().toString().contains("EscalationJob.escalateDueTickets"))
                .map(CronTask::getExpression)
                .toList();

        // Then: the escalation job runs on its schedule
        assertThat(cronOfTheJob).containsExactly("0 */5 * * * *");
    }


    private Ticket highTicket() {
        Ticket ticket = Ticket.create("Network down in lab C-101", "No connection in the whole lab.",
                "Network", "ext. 2204", 1L, CREATED);
        ticket.changePriority(Priority.HIGH, 3L, Role.MANAGER, CREATED);
        return ticket;
    }
}
