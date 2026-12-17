package com.group9.helpdesk.ticket.domain;

import java.time.Duration;
import java.time.Instant;

public class ReopenPolicy {

    public static final int MAX_REOPENS = 2;

    public boolean canReopen(int previousReopens) {
        return previousReopens < MAX_REOPENS;
    }

    public boolean isWithinReopenWindow(Instant resolvedAt, Instant now) {
        Instant reopenDeadline = resolvedAt.plus(Duration.ofDays(7));
        return !now.isAfter(reopenDeadline);
    }
}