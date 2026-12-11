package com.group9.helpdesk.ticket.domain;

public class TransitionNotPermittedException extends RuntimeException {

    public TransitionNotPermittedException(String message) {
        super(message);
    }
}
