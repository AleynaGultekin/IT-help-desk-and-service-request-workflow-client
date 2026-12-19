package com.group9.helpdesk.ticket.domain;

import java.time.Instant;
import java.util.EnumSet;

/** Decides whether a ticket must be escalated (CR-1, SR-21). */
public class EscalationPolicy {

    private final DeadlineCalculator calculator;

    public EscalationPolicy(DeadlineCalculator calculator) {
        this.calculator = calculator;
    }

    public boolean shouldEscalateForFirstResponse(Priority priority, Status status,
                                                  Instant createdAt, Instant firstRespondedAt) {
        if (priority != Priority.HIGH && priority != Priority.CRITICAL) {
            return false;
        }

        if (EnumSet.of(Status.CANCELLED, Status.RESOLVED, Status.CLOSED).contains(status)) {
            return false;
        }

        return calculator.isResponseOverdue(priority, createdAt, firstRespondedAt);
    }
}
