package com.group9.helpdesk.ticket.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketTest {

    @Test
    void assignTechnicianSetsStatusAndAssignee() {
        // Arrange
        Ticket ticket = new Ticket(
                "Printer broken",
                "Printer does not work",
                "Hardware",
                "test@example.com",
                1L
        );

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
        Ticket ticket = new Ticket(
                "Printer broken",
                "Printer does not work",
                "Hardware",
                "test@example.com",
                1L
        );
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
        Ticket ticket = new Ticket(
                "Printer broken",
                "Printer does not work",
                "Hardware",
                "test@example.com",
                1L
        );

        Long assignedTechnicianId = 2L;
        Long otherTechnicianId = 3L;

        ticket.assign(assignedTechnicianId);
        ticket.start(assignedTechnicianId);

        // Act + Assert
        assertThrows(
                TransitionNotPermittedException.class,
                () -> ticket.resolve(otherTechnicianId)
        );

        assertEquals(Status.IN_PROGRESS, ticket.getStatus());
    }
}