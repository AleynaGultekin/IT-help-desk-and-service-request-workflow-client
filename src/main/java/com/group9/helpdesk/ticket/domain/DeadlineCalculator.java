
package com.group9.helpdesk.ticket.domain;

import java.time.Duration;
import java.time.Clock;
import java.time.Instant;

public class DeadlineCalculator {

    private final Clock clock;

    public DeadlineCalculator(Clock clock) {
        this.clock = clock;
    }

    public Instant responseDeadline(Priority priority, Instant createdAt) {
        if (priority == Priority.CRITICAL) {
            return createdAt.plus(Duration.ofHours(1));
        }
        return createdAt.plus(Duration.ofHours(4));
    }

    public boolean isResponseOverdue(Priority priority, Instant createdAt) {
        return clock.instant().isAfter(responseDeadline(priority, createdAt));
    }
}


