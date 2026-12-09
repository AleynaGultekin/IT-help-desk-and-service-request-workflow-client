package com.group9.helpdesk.ticket.domain;

public class ReopenPolicy {

    public static final int MAX_REOPENS = 2;

    public boolean canReopen(int previousReopens) {
        return previousReopens < MAX_REOPENS;
    }
}
