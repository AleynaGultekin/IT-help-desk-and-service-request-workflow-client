package com.group9.helpdesk.ticket.domain;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TicketTest {

    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-12-17T09:00:00Z"), ZoneOffset.UTC);

    @Test
    void assignTechnicianSetsStatusAndAssignee() {
        // Arrange
        Ticket ticket = newTicket();
        Long technicianId = 2L;

        // Act
        ticket.assign(technicianId, CLOCK);

        // Assert
        assertEquals(Status.ASSIGNED, ticket.getStatus());
        assertEquals(technicianId, ticket.getAssigneeId());
    }

    @Test
    void assignedTechnicianStartsWorkAndStatusChangesToInProgress() {
        // Arrange
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId, CLOCK);

        // Act
        ticket.start(technicianId);

        // Assert
        assertEquals(Status.IN_PROGRESS, ticket.getStatus());
        assertEquals(technicianId, ticket.getAssigneeId());
    }

    @Test
    void differentTechnicianCannotResolveTicketAndStatusRemainsInProgress() {
        // Arrange
        Ticket ticket = newTicket();
        Long assignedTechnicianId = 2L;
        Long otherTechnicianId = 3L;
        ticket.assign(assignedTechnicianId, CLOCK);
        ticket.start(assignedTechnicianId);

        // Act + Assert
        assertThrows(
                TransitionNotPermittedException.class,
                () -> ticket.resolve(otherTechnicianId, "Replaced the toner cartridge", "Hardware", CLOCK)
        );
        assertEquals(Status.IN_PROGRESS, ticket.getStatus());
    }

    @Test
    void noteShorterThan20CharactersIsRejectedAndStatusRemainsInProgress() {
        // Arrange
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId, CLOCK);
        ticket.start(technicianId);
        String shortNote = "a".repeat(19);

        // Act + Assert
        assertThrows(
                InvalidTicketInputException.class,
                () -> ticket.resolve(technicianId, shortNote, "Hardware", CLOCK)
        );

        assertEquals(Status.IN_PROGRESS, ticket.getStatus());
    }

    @Test
    void noteWith20CharactersResolvesTicketAndStoresNoteAndCategory() {
        // Arrange
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId, CLOCK);
        ticket.start(technicianId);
        String note = "a".repeat(20);

        // Act
        ticket.resolve(technicianId, note, "Hardware", CLOCK);

        // Assert
        assertEquals(Status.RESOLVED, ticket.getStatus());
        assertEquals(note, ticket.getResolutionNote());
        assertEquals("Hardware", ticket.getResolutionCategory());
    }

    private Ticket newTicket() {
        return new Ticket(
                "Printer broken",
                "Printer does not work",
                "Hardware",
                "test@example.com",
                1L
        );
    }

    @Test
    void assignOnResolvedTicketIsRejectedAndStatusRemainsResolved() {
        // Given: a resolved ticket
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        Long otherTechnicianId = 3L;

        ticket.assign(technicianId, CLOCK);
        ticket.start(technicianId);
        ticket.resolve(technicianId, "Replaced the toner cartridge", "Hardware", CLOCK);

        // When / Then
        assertThatThrownBy(() -> ticket.assign(otherTechnicianId, CLOCK))
                .isInstanceOf(InvalidTicketStateException.class);

        assertThat(ticket.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(ticket.getAssigneeId()).isEqualTo(technicianId);
    }

    @Test
    void startOnTicketInProgressIsRejectedAndStatusRemainsInProgress() {
        // Given: a ticket that is already in progress
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId, CLOCK);
        ticket.start(technicianId);

        // When / Then
        assertThatThrownBy(() -> ticket.start(technicianId))
                .isInstanceOf(InvalidTicketStateException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.IN_PROGRESS);
    }

    @Test
    void assignWithoutTechnicianIsRejectedAndStatusRemainsNew() {
        // Given: a new ticket
        Ticket ticket = newTicket();

        // When / Then
        assertThatThrownBy(() -> ticket.assign(null, CLOCK))
                .isInstanceOf(InvalidTicketInputException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.NEW);
        assertThat(ticket.getAssigneeId()).isNull();
    }

    @Test
    void resolveFromAssignedIsRejectedAndStatusRemainsAssigned() {
        // Given: an assigned ticket, work not started
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId, CLOCK);

        // When / Then
        assertThatThrownBy(() -> ticket.resolve(technicianId, "Replaced the toner cartridge", "Hardware", CLOCK))
                .isInstanceOf(InvalidTicketStateException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.ASSIGNED);
    }

    @Test
    void noteWithOnlySpacesIsRejectedAndStatusRemainsInProgress() {
        // Given: a ticket in progress
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId, CLOCK);
        ticket.start(technicianId);
        String blankNote = " ".repeat(25);

        // When / Then
        assertThatThrownBy(() -> ticket.resolve(technicianId, blankNote, "Hardware", CLOCK))
                .isInstanceOf(InvalidTicketInputException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.IN_PROGRESS);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void missingCategoryIsRejectedAndStatusRemainsInProgress(String category) {
        // Given: a ticket in progress
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId, CLOCK);
        ticket.start(technicianId);

        // When / Then
        assertThatThrownBy(() -> ticket.resolve(technicianId, "Replaced the toner cartridge", category, CLOCK))
                .isInstanceOf(InvalidTicketInputException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.IN_PROGRESS);
    }

    @Test
    void assignRecordsFirstResponseTimeFromClock() {
        // Given: a new ticket and a fixed clock
        Ticket ticket = newTicket();
        Long technicianId = 2L;

        // When
        ticket.assign(technicianId, CLOCK);

        // Then
        assertThat(ticket.getFirstRespondedAt()).isEqualTo(CLOCK.instant());
    }

    @Test
    void resolveRecordsResolutionTimeFromClock() {
        // Given: a ticket in progress, assigned at 09:00
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId, CLOCK);
        ticket.start(technicianId);
        Clock resolveClock = Clock.fixed(Instant.parse("2026-12-17T11:30:00Z"), ZoneOffset.UTC);

        // When: resolved at 11:30
        ticket.resolve(technicianId, "Replaced the toner cartridge", "Hardware", resolveClock);

        // Then
        assertThat(ticket.getResolvedAt()).isEqualTo(resolveClock.instant());
    }

    @Test
    void reassignKeepsTheFirstResponseTime() {
        // Given: assigned at 09:00
        Ticket ticket = newTicket();
        ticket.assign(2L, CLOCK);
        Clock reassignClock = Clock.fixed(Instant.parse("2026-12-17T15:00:00Z"), ZoneOffset.UTC);

        // When: reassigned to another technician at 15:00
        ticket.assign(3L, reassignClock);

        // Then: the first response is still 09:00
        assertThat(ticket.getFirstRespondedAt()).isEqualTo(CLOCK.instant());
        assertThat(ticket.getAssigneeId()).isEqualTo(3L);
    }

    @Test
    void resolutionNoteIsStoredWithoutLeadingAndTrailingSpaces() {
        // Given: a ticket in progress
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId, CLOCK);
        ticket.start(technicianId);

        // When: the note has spaces before and after the text
        ticket.resolve(technicianId, "   Replaced the toner cartridge   ", "Hardware", CLOCK);

        // Then: the stored note is stripped
        assertThat(ticket.getResolutionNote()).isEqualTo("Replaced the toner cartridge");
    }

    @Test
    void resolveRecordsOneHistoryEntryWithTechnicianStatusChangeAndClockTime() {
        // Given: a ticket in progress, assigned to technician 2
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId, CLOCK);
        ticket.start(technicianId);
        Clock resolveClock = Clock.fixed(Instant.parse("2026-12-17T11:00:00Z"), ZoneOffset.UTC);

        // When: the technician resolves it at 11:00
        ticket.resolve(technicianId, "Replaced the faulty network cable.", "Hardware", resolveClock);

        // Then: the last history entry records who, what and when
        assertThat(ticket.getHistory()).last().isEqualTo(new TicketHistoryEntry(
                resolveClock.instant(),
                technicianId,
                "status",
                Status.IN_PROGRESS.name(),
                Status.RESOLVED.name(),
                null));
    }

    @Test
    void failedResolveLeavesTheHistoryUnchanged() {
        // Given: a ticket in progress with no history entries yet
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId, CLOCK);
        ticket.start(technicianId);

        // When: the technician tries to resolve with a note that is too short
        assertThatThrownBy(() -> ticket.resolve(technicianId, "Fixed it", "Hardware", CLOCK))
                .isInstanceOf(InvalidTicketInputException.class);

        // Then: nothing was recorded
        assertThat(ticket.getHistory()).isEmpty();
        assertThat(ticket.getStatus()).isEqualTo(Status.IN_PROGRESS);
    }
}
