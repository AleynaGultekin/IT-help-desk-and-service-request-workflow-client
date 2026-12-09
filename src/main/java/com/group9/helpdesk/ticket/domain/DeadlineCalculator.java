package com.group9.helpdesk.ticket.domain;

import java.time.Clock;
import java.time.Instant;

public class DeadlineCalculator {

    private final Clock clock;

    public DeadlineCalculator(Clock clock) {
        this.clock = clock;
    }

    public Instant responseDeadline(Priority priority, Instant createdAt) {
        return createdAt; // stub: intentionally wrong, replaced in GREEN
    }

    public boolean isResponseOverdue(Priority priority, Instant createdAt) {
        return false; // stub: intentionally wrong, replaced in GREEN
    }
}

