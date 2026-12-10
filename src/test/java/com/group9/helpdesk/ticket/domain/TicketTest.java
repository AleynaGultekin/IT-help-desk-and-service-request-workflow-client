package com.group9.helpdesk.ticket.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
