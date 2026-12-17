package com.group9.helpdesk.ticket.domain;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

public class DeadlineCalculator {

    private final Clock clock;

    public DeadlineCalculator(Clock clock) {
        this.clock = clock;
    }

    public boolean isResponseOverdue(Priority priority, Instant createdAt) {
        return clock.instant().isAfter(responseDeadline(priority, createdAt));
    }

    public boolean isResponseOverdue(Priority priority, Instant createdAt, Instant firstRespondedAt) {
        Instant deadline = responseDeadline(priority, createdAt);

        if (firstRespondedAt != null && !firstRespondedAt.isAfter(deadline)) {
            return false;
        }

        return clock.instant().isAfter(deadline);
    }

    public Instant responseDeadline(Priority priority, Instant createdAt) {
        return createdAt.plus(responseTime(priority));
    }

    public Instant resolutionDeadline(Priority priority, Instant createdAt) {
        if (priority == Priority.CRITICAL) {
            return createdAt.plus(Duration.ofHours(8));
        }

        if (priority == Priority.MEDIUM) {
            return createdAt.plus(Duration.ofHours(72));
        }

        if (priority == Priority.LOW) {
            return createdAt.plus(Duration.ofHours(120));
        }

        return createdAt.plus(Duration.ofHours(24));
    }
    
    private Duration responseTime(Priority priority) {
        return switch (priority) {
            case CRITICAL -> Duration.ofHours(1);
            case HIGH -> Duration.ofHours(4);
            case MEDIUM -> Duration.ofHours(8);
            case LOW -> Duration.ofHours(24);
        };
    }
}
