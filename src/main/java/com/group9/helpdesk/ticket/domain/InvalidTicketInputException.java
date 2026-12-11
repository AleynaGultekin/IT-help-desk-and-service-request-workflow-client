package com.group9.helpdesk.ticket.domain;

public class InvalidTicketInputException extends RuntimeException {

    public InvalidTicketInputException(String message) {
        super(message);
    }
}