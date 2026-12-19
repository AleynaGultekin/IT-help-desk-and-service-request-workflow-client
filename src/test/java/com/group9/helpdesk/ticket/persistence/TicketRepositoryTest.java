package com.group9.helpdesk.ticket.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.group9.helpdesk.TestcontainersConfiguration;
import com.group9.helpdesk.ticket.domain.Ticket;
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

/** Integration tests against PostgreSQL in Testcontainers (HD-111, D12). */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@TestPropertySource(locations = "classpath:demo-users-test.properties")
class TicketRepositoryTest {

    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-12-17T09:00:00Z"), ZoneOffset.UTC);

    @Autowired
    TicketRepository repository;

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void savedTicketIsLoadedWithAllFields() {
        // Given: a new ticket, assigned to technician 2
        Ticket ticket = Ticket.create("Printer on floor 2 is broken",
                "It shows error E5 and prints nothing.", "Hardware", "ext. 1234", 1L, CLOCK);
        ticket.assign(2L, CLOCK);

        // When: it is saved and loaded again in a new transaction
        Long id = repository.saveAndFlush(ticket).getId();
        Ticket loaded = repository.findById(id).orElseThrow();

        // Then: every field survives the round trip
        assertThat(id).isNotNull();
        assertThat(loaded).usingRecursiveComparison().isEqualTo(ticket);
    }

    @Test
    void historyOfAResolvedTicketIsLoadedFromTheDatabase() {
        // Given: a resolved ticket with one history entry (HD-102)
        Ticket ticket = Ticket.create("Printer on floor 2 is broken",
                "It shows error E5 and prints nothing.", "Hardware", "ext. 1234", 1L, CLOCK);
        ticket.assign(2L, CLOCK);
        ticket.start(2L);
        ticket.resolve(2L, "Replaced the toner and cleaned the rollers.", "Hardware", CLOCK);

        // When: it is saved and loaded again
        Long id = repository.saveAndFlush(ticket).getId();
        Ticket loaded = repository.findById(id).orElseThrow();

        // Then: the history comes back with the same entries in the same order
        assertThat(loaded.getHistory()).isNotEmpty();
        assertThat(loaded.getHistory()).containsExactlyElementsOf(ticket.getHistory());
    }

    @Test
    void secondConcurrentChangeIsRejectedAndTheFirstOneIsKept() {
        // Given: a saved new ticket, opened by two managers at the same time
        Ticket ticket = Ticket.create("Printer on floor 2 is broken",
                "It shows error E5 and prints nothing.", "Hardware", "ext. 1234", 1L, CLOCK);
        Long id = repository.saveAndFlush(ticket).getId();
        Ticket firstManagersCopy = repository.findById(id).orElseThrow();
        Ticket secondManagersCopy = repository.findById(id).orElseThrow();

        // When: the first manager assigns technician 2 and saves
        firstManagersCopy.assign(2L, CLOCK);
        repository.saveAndFlush(firstManagersCopy);

        // Then: the second manager's older copy (technician 3) is rejected
        secondManagersCopy.assign(3L, CLOCK);
        assertThatThrownBy(() -> repository.saveAndFlush(secondManagersCopy))
                .isInstanceOf(OptimisticLockingFailureException.class);
        assertThat(repository.findById(id).orElseThrow().getAssigneeId()).isEqualTo(2L);
    }
}
