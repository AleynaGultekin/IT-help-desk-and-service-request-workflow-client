package com.group9.helpdesk.ticket.domain;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;

/** Decides whether a ticket must be escalated (CR-1, SR-21). */
public class EscalationPolicy {

    /** E1: only High and Critical tickets are escalated. */
    private static final Set<Priority> ESCALATED_PRIORITIES = EnumSet.of(Priority.HIGH, Priority.CRITICAL);

    /** A ticket in a terminal status is never escalated. */
    private static final Set<Status> TERMINAL_STATUSES =
            EnumSet.of(Status.CANCELLED, Status.RESOLVED, Status.CLOSED);

    private final DeadlineCalculator calculator;

    public EscalationPolicy(DeadlineCalculator calculator) {
        this.calculator = calculator;
    }

    public boolean shouldEscalateForFirstResponse(Priority priority, Status status,
                                                  Instant createdAt, Instant firstRespondedAt) {
        if (!ESCALATED_PRIORITIES.contains(priority) || TERMINAL_STATUSES.contains(status)) {
            return false;
        }
        return calculator.isResponseOverdue(priority, createdAt, firstRespondedAt);
    }

    public boolean shouldEscalateForResolution(Priority priority, Status status, Instant createdAt) {
        if (!ESCALATED_PRIORITIES.contains(priority)) {
            return false;
        }

        if (TERMINAL_STATUSES.contains(status)) {
            return false;
        }

        if (status == Status.ON_HOLD) {
            return false;
        }

        return calculator.isResolutionOverdue(priority, createdAt);
    }
}
