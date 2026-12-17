package com.group9.helpdesk.ticket.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TicketTest {

    @Test
    void assignTechnicianSetsStatusAndAssignee() {
        // Arrange
        Ticket ticket = newTicket();
        Long technicianId = 2L;

        // Act
        ticket.assign(technicianId);

        // Assert
        assertEquals(Status.ASSIGNED, ticket.getStatus());
        assertEquals(technicianId, ticket.getAssigneeId());
    }

    @Test
    void assignedTechnicianStartsWorkAndStatusChangesToInProgress() {
        // Arrange
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId);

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
        ticket.assign(assignedTechnicianId);
        ticket.start(assignedTechnicianId);

        // Act + Assert
        assertThrows(
                TransitionNotPermittedException.class,
                () -> ticket.resolve(otherTechnicianId, "Replaced the toner cartridge", "Hardware")
        );
        assertEquals(Status.IN_PROGRESS, ticket.getStatus());
    }

    @Test
    void noteShorterThan20CharactersIsRejectedAndStatusRemainsInProgress() {
        // Arrange
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId);
        ticket.start(technicianId);
        String shortNote = "a".repeat(19);

        // Act + Assert
        assertThrows(
                InvalidTicketInputException.class,
                () -> ticket.resolve(technicianId, shortNote, "Hardware")
        );

        assertEquals(Status.IN_PROGRESS, ticket.getStatus());
    }

    @Test
    void noteWith20CharactersResolvesTicketAndStoresNoteAndCategory() {
        // Arrange
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId);
        ticket.start(technicianId);
        String note = "a".repeat(20);

        // Act
        ticket.resolve(technicianId, note, "Hardware");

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

        ticket.assign(technicianId);
        ticket.start(technicianId);
        ticket.resolve(technicianId, "Replaced the toner cartridge", "Hardware");

        // When / Then
        assertThatThrownBy(() -> ticket.assign(otherTechnicianId))
                .isInstanceOf(InvalidTicketStateException.class);

        assertThat(ticket.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(ticket.getAssigneeId()).isEqualTo(technicianId);
    }

    @Test
    void startOnTicketInProgressIsRejectedAndStatusRemainsInProgress() {
        // Given: a ticket that is already in progress
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId);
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
        assertThatThrownBy(() -> ticket.assign(null))
                .isInstanceOf(InvalidTicketInputException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.NEW);
        assertThat(ticket.getAssigneeId()).isNull();
    }

    @Test
    void resolveFromAssignedIsRejectedAndStatusRemainsAssigned() {
        // Given: an assigned ticket, work not started
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId);

        // When / Then
        assertThatThrownBy(() -> ticket.resolve(technicianId, "Replaced the toner cartridge", "Hardware"))
                .isInstanceOf(InvalidTicketStateException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.ASSIGNED);
    }

    @Test
    void noteWithOnlySpacesIsRejectedAndStatusRemainsInProgress() {
        // Given: a ticket in progress
        Ticket ticket = newTicket();
        Long technicianId = 2L;
        ticket.assign(technicianId);
        ticket.start(technicianId);
        String blankNote = " ".repeat(25);

        // When / Then
        assertThatThrownBy(() -> ticket.resolve(technicianId, blankNote, "Hardware"))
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
        ticket.assign(technicianId);
        ticket.start(technicianId);

        // When / Then
        assertThatThrownBy(() -> ticket.resolve(technicianId, "Replaced the toner cartridge", category))
                .isInstanceOf(InvalidTicketInputException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.IN_PROGRESS);
    }
}
