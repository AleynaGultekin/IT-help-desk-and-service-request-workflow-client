package com.group9.helpdesk.ticket.domain;

import java.time.Clock;
import java.time.Duration;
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

        int entriesBefore = ticket.getHistory().size();

        // When: the technician resolves it at 11:00
        ticket.resolve(technicianId, "Replaced the faulty network cable.", "Hardware", resolveClock);

        // Then: exactly one entry was added, and it records who, what and when
        assertThat(ticket.getHistory()).hasSize(entriesBefore + 1);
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
        // Given: a ticket in progress and its history so far
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId, CLOCK);
        ticket.start(technicianId);
        var historyBefore = ticket.getHistory();

        // When: the technician tries to resolve with a note that is too short
        assertThatThrownBy(() -> ticket.resolve(technicianId, "Fixed it", "Hardware", CLOCK))
                .isInstanceOf(InvalidTicketInputException.class);

        // Then: the history is unchanged
        assertThat(ticket.getHistory()).isEqualTo(historyBefore);
        assertThat(ticket.getStatus()).isEqualTo(Status.IN_PROGRESS);
    }

    @Test
    void reopenOnTicketInProgressIsRejectedAndStatusRemainsInProgress() {
        // Given: a ticket in progress
        Ticket ticket = newTicket();
        ticket.assign(2L, CLOCK);
        ticket.start(2L);

        // When / Then: the owner tries to reopen it
        assertThatThrownBy(() -> ticket.reopen(1L, Role.REQUESTER, "Printer is still not working", CLOCK))
                .isInstanceOf(InvalidTicketStateException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.IN_PROGRESS);
        assertThat(ticket.getReopenCount()).isZero();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void reopenWithoutReasonIsRejectedAndStatusRemainsResolved(String reason) {
        // Given: a resolved ticket
        Ticket ticket = resolvedTicket();

        // When / Then: the owner reopens it without a reason
        assertThatThrownBy(() -> ticket.reopen(1L, Role.REQUESTER, reason, CLOCK))
                .isInstanceOf(InvalidTicketInputException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(ticket.getReopenCount()).isZero();
    }

    @Test
    void reopenMovesTicketToAssignedKeepsAssigneeAndCountsTheReopen() {
        // Given: a resolved ticket, assigned to technician 2
        Ticket ticket = resolvedTicket();

        // When: the owner reopens it with a reason
        ticket.reopen(1L, Role.REQUESTER, "Printer is still not working", CLOCK);

        // Then: Assigned again, same technician, one reopen counted
        assertThat(ticket.getStatus()).isEqualTo(Status.ASSIGNED);
        assertThat(ticket.getAssigneeId()).isEqualTo(2L);
        assertThat(ticket.getReopenCount()).isEqualTo(1);
    }

    @Test
    void thirdReopenIsRejectedAndCountStaysTwo() {
        // Given: a ticket that was already reopened twice and resolved again
        Ticket ticket = resolvedTicket();
        reopenAndResolveAgain(ticket);
        reopenAndResolveAgain(ticket);

        // When / Then: a third reopen
        assertThatThrownBy(() -> ticket.reopen(1L, Role.REQUESTER, "Printer is still not working", CLOCK))
                .isInstanceOf(InvalidTicketStateException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(ticket.getReopenCount()).isEqualTo(2);
    }

    @Test
    void reopenExactlySevenDaysAfterResolutionIsAccepted() {
        // Given: a ticket resolved at 09:00
        Ticket ticket = resolvedTicket();
        Clock sevenDaysLater = Clock.offset(CLOCK, Duration.ofDays(7));

        // When: reopened exactly 7 days later
        ticket.reopen(1L, Role.REQUESTER, "Printer is still not working", sevenDaysLater);

        // Then: still inside the window
        assertThat(ticket.getStatus()).isEqualTo(Status.ASSIGNED);
    }

    @Test
    void reopenOneSecondAfterSevenDaysIsRejectedAndStatusRemainsResolved() {
        // Given: a ticket resolved at 09:00
        Ticket ticket = resolvedTicket();
        Clock tooLate = Clock.offset(CLOCK, Duration.ofDays(7).plusSeconds(1));

        // When / Then: reopened 7 days and 1 second later
        assertThatThrownBy(() -> ticket.reopen(1L, Role.REQUESTER, "Printer is still not working", tooLate))
                .isInstanceOf(InvalidTicketStateException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(ticket.getReopenCount()).isZero();
    }

    @Test
    void emptyReasonOnTicketWithNoReopensLeftGives400Not409() {
        // Given: a ticket with no reopens left
        Ticket ticket = resolvedTicket();
        reopenAndResolveAgain(ticket);
        reopenAndResolveAgain(ticket);

        // When / Then: an empty reason is reported first (400, not 409)
        assertThatThrownBy(() -> ticket.reopen(1L, Role.REQUESTER, "", CLOCK))
                .isInstanceOf(InvalidTicketInputException.class);
        assertThat(ticket.getReopenCount()).isEqualTo(2);
    }

    @Test
    void anotherRequesterCannotReopenAndStatusRemainsResolved() {
        // Given: a resolved ticket owned by requester 1
        Ticket ticket = resolvedTicket();

        // When / Then: requester 5 tries to reopen it
        assertThatThrownBy(() -> ticket.reopen(5L, Role.REQUESTER, "Printer is still not working", CLOCK))
                .isInstanceOf(TransitionNotPermittedException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(ticket.getReopenCount()).isZero();
    }

    @Test
    void technicianCannotReopenAndStatusRemainsResolved() {
        // Given: a resolved ticket
        Ticket ticket = resolvedTicket();

        // When / Then: the assigned technician tries to reopen it
        assertThatThrownBy(() -> ticket.reopen(2L, Role.TECHNICIAN, "Printer is still not working", CLOCK))
                .isInstanceOf(TransitionNotPermittedException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.RESOLVED);
    }

    @Test
    void nullRequesterIdIsNeverTheOwner() {
        // Given: a resolved ticket without a requester id
        Ticket ticket = new Ticket("Printer broken", "Printer does not work", "Hardware",
                "test@example.com", null);
        ticket.assign(2L, CLOCK);
        ticket.start(2L);
        ticket.resolve(2L, "Replaced the faulty network cable.", "Hardware", CLOCK);

        // When / Then: a caller with a null id tries to reopen it (fail closed)
        assertThatThrownBy(() -> ticket.reopen(null, Role.REQUESTER, "Printer is still not working", CLOCK))
                .isInstanceOf(TransitionNotPermittedException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.RESOLVED);
    }

    @Test
    void managerCanReopenATicketOfAnotherUser() {
        // Given: a resolved ticket owned by requester 1
        Ticket ticket = resolvedTicket();

        // When: manager 3 reopens it
        ticket.reopen(3L, Role.MANAGER, "Printer is still not working", CLOCK);

        // Then: the reopen is accepted
        assertThat(ticket.getStatus()).isEqualTo(Status.ASSIGNED);
        assertThat(ticket.getReopenCount()).isEqualTo(1);
    }

    @Test
    void reopenRecordsOneHistoryEntryWithUserReasonAndClockTime() {
        // Given: a resolved ticket owned by requester 1
        Ticket ticket = resolvedTicket();
        int entriesBefore = ticket.getHistory().size();
        Clock reopenClock = Clock.offset(CLOCK, Duration.ofDays(2));

        // When: the owner reopens it two days later with a reason
        ticket.reopen(1L, Role.REQUESTER, "Printer is still not working", reopenClock);

        // Then: the status entry with who, what, why and when is last (SR-13, R8); SR-25 adds the resolution deadline entry before it
        assertThat(ticket.getHistory()).hasSize(entriesBefore + 2);
        assertThat(ticket.getHistory()).last().isEqualTo(new TicketHistoryEntry(
                reopenClock.instant(),
                1L,
                "status",
                Status.RESOLVED.name(),
                Status.ASSIGNED.name(),
                "Printer is still not working"));
    }

    @Test
    void rejectedReopenLeavesTheHistoryUnchanged() {
        // Given: a resolved ticket and its history
        Ticket ticket = resolvedTicket();
        var historyBefore = ticket.getHistory();

        // When: the owner tries to reopen it without a reason
        assertThatThrownBy(() -> ticket.reopen(1L, Role.REQUESTER, "   ", CLOCK))
                .isInstanceOf(InvalidTicketInputException.class);

        // Then: nothing was recorded
        assertThat(ticket.getHistory()).isEqualTo(historyBefore);
        assertThat(ticket.getStatus()).isEqualTo(Status.RESOLVED);
    }

    private Ticket resolvedTicket() {
        Ticket ticket = newTicket();
        ticket.assign(2L, CLOCK);
        ticket.start(2L);
        ticket.resolve(2L, "Replaced the faulty network cable.", "Hardware", CLOCK);
        return ticket;
    }

    private void reopenAndResolveAgain(Ticket ticket) {
        ticket.reopen(1L, Role.REQUESTER, "Printer is still not working", CLOCK);
        ticket.start(2L);
        ticket.resolve(2L, "Replaced the faulty network cable.", "Hardware", CLOCK);
    }
}
