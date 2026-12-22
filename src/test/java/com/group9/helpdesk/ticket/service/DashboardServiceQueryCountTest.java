package com.group9.helpdesk.ticket.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.group9.helpdesk.TestcontainersConfiguration;
import com.group9.helpdesk.ticket.domain.Role;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.persistence.TicketRepository;
import jakarta.persistence.EntityManagerFactory;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

/** NFR-1 (HD-138): the dashboard must not load the history of each ticket with its own query (N+1). */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@TestPropertySource(locations = "classpath:demo-users-test.properties")
class DashboardServiceQueryCountTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC);

    @Autowired
    TicketRepository repository;

    @Autowired
    DashboardService service;

    @Autowired
    EntityManagerFactory entityManagerFactory;

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void dashboardLoadsTheHistoryOfManyTicketsWithFewQueries() {
        // Given: many stored tickets, each assigned, so each has a history entry
        List<Ticket> tickets = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            Ticket ticket = Ticket.create("Ticket " + i, "It does not work.", "Hardware", "ext. 2204", 1L, CLOCK);
            ticket.assign(2L, CLOCK);
            tickets.add(ticket);
        }
        repository.saveAll(tickets);
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();

        // When: the manager opens the dashboard
        service.forUser(3L, Role.MANAGER);

        // Then: the SQL statements do not grow with the number of tickets
        assertThat(statistics.getPrepareStatementCount()).isLessThanOrEqualTo(2);
    }
    @Test
    void dashboardReadsOnlyOpenTicketsFromTheDatabase() {
        // Given: 50 open (assigned) and 50 closed-out (resolved) tickets
        List<Ticket> tickets = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            Ticket open = Ticket.create("Open " + i, "It does not work.", "Hardware", "ext. 2204", 1L, CLOCK);
            open.assign(2L, CLOCK);
            tickets.add(open);
            Ticket resolved = Ticket.create("Resolved " + i, "It does not work.", "Hardware", "ext. 2204", 1L, CLOCK);
            resolved.assign(2L, CLOCK);
            resolved.start(2L);
            resolved.resolve(2L, "Replaced the part and tested it.", "Hardware", CLOCK);
            tickets.add(resolved);
        }
        repository.saveAll(tickets);
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();

        // When: the manager opens the dashboard
        service.forUser(3L, Role.MANAGER);

        // Then: only the open tickets were loaded from the database
        assertThat(statistics.getEntityLoadCount()).isEqualTo(50L);
    }
}
