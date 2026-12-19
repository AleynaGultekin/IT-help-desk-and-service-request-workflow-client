package com.group9.helpdesk.ticket.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/** SR-5 (domain part) and SR-6: setting the priority of a ticket. */
class TicketPriorityTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-17T09:00:00Z"), ZoneOffset.UTC);
    private static final Long MANAGER_ID = 9L;

    private Ticket newTicket() {
        return Ticket.create("Printer broken", "Printer does not work", "Hardware", "test@example.com", 1L, CLOCK);
    }

    @Test
    void managerSetsThePriorityOfANewTicket() {
        // Given
        Ticket ticket = newTicket();

        // When
        ticket.changePriority(Priority.HIGH, MANAGER_ID, Role.MANAGER, CLOCK);

        // Then
        assertThat(ticket.getPriority()).isEqualTo(Priority.HIGH);
    }

    @Test
    void priorityChangeIsRecordedInTheHistory() {
        // Given: a new ticket without a priority, the clock shows 09:00
        Ticket ticket = newTicket();

        // When
        ticket.changePriority(Priority.HIGH, MANAGER_ID, Role.MANAGER, CLOCK);

        // Then: one entry – who, which field, old value, new value (SR-6)
        assertThat(ticket.getHistory()).containsExactly(new TicketHistoryEntry(
                Instant.parse("2026-12-17T09:00:00Z"), MANAGER_ID, "priority", null, "HIGH", null));
    }

    @Test
    void technicianCannotChangeThePriority() {
        // Given
        Ticket ticket = newTicket();

        // When / Then: 403 and nothing changes (SR-5)
        assertThatThrownBy(() -> ticket.changePriority(Priority.HIGH, 2L, Role.TECHNICIAN, CLOCK))
                .isInstanceOf(TransitionNotPermittedException.class);
        assertThat(ticket.getPriority()).isNull();
        assertThat(ticket.getHistory()).isEmpty();
    }

    @Test
    void requesterCannotChangeThePriority() {
        // Given: the requester who owns the ticket
        Ticket ticket = newTicket();

        // When / Then: 403 and nothing changes (SR-5)
        assertThatThrownBy(() -> ticket.changePriority(Priority.HIGH, 1L, Role.REQUESTER, CLOCK))
                .isInstanceOf(TransitionNotPermittedException.class);
        assertThat(ticket.getPriority()).isNull();
        assertThat(ticket.getHistory()).isEmpty();
    }

    @Test
    void priorityIsRequired() {
        // Given
        Ticket ticket = newTicket();

        // When / Then: 400 and nothing changes
        assertThatThrownBy(() -> ticket.changePriority(null, MANAGER_ID, Role.MANAGER, CLOCK))
                .isInstanceOf(InvalidTicketInputException.class);
        assertThat(ticket.getPriority()).isNull();
        assertThat(ticket.getHistory()).isEmpty();
    }

    @Test
    void priorityOfAClosedTicketCannotBeChanged() {
        // Given: resolved at 09:00, auto-closed 7 days and 1 second later (T10, HD-116)
        Ticket ticket = newTicket();
        ticket.assign(2L, CLOCK);
        ticket.start(2L);
        ticket.resolve(2L, "Replaced the toner and cleaned the rollers.", "Hardware", CLOCK);
        Clock later = Clock.offset(CLOCK, Duration.ofDays(7).plusSeconds(1));
        ticket.autoCloseIfDue(later);
        var historyBefore = ticket.getHistory();

        // When / Then: 409 and nothing changes (T13, T14)
        assertThatThrownBy(() -> ticket.changePriority(Priority.HIGH, MANAGER_ID, Role.MANAGER, later))
                .isInstanceOf(InvalidTicketStateException.class);
        assertThat(ticket.getPriority()).isNull();
        assertThat(ticket.getHistory()).isEqualTo(historyBefore);
    }
}
