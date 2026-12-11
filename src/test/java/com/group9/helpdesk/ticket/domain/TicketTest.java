package com.group9.helpdesk.ticket.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
}
