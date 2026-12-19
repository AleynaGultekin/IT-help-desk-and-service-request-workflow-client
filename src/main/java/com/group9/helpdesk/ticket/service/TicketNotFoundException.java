package com.group9.helpdesk.ticket.service;

/** No ticket with this id (404, HD-120). */
public class TicketNotFoundException extends RuntimeException {

    public TicketNotFoundException(Long id) {
        super("Ticket " + id + " not found.");
    }
}
