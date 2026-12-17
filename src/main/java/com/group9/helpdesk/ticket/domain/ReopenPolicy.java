package com.group9.helpdesk.ticket.domain;

import java.time.Duration;
import java.time.Instant;

public class ReopenPolicy {

    public static final int MAX_REOPENS = 2;
    public static final Duration REOPEN_WINDOW = Duration.ofDays(7);

    public boolean canReopen(int previousReopens) {
        return previousReopens < MAX_REOPENS;
    }

    public boolean isWithinReopenWindow(Instant resolvedAt, Instant now) {
        Instant reopenDeadline = resolvedAt.plus(REOPEN_WINDOW);
        return !now.isAfter(reopenDeadline);
    }
}