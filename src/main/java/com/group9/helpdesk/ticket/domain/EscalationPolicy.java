package com.group9.helpdesk.ticket.domain;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;

/** Decides whether a ticket must be escalated (CR-1, SR-21). */
public class EscalationPolicy {

    /** E1: only High and Critical tickets are escalated. */
    private static final Set<Priority> ESCALATED_PRIORITIES = EnumSet.of(Priority.HIGH, Priority.CRITICAL);

    /** SR-21: only New, Assigned and In Progress tickets are escalated (not On Hold – E8 – and not terminal). */
    private static final Set<Status> ESCALATABLE_STATUSES =
            EnumSet.of(Status.NEW, Status.ASSIGNED, Status.IN_PROGRESS);

    private final DeadlineCalculator calculator;

    public EscalationPolicy(DeadlineCalculator calculator) {
        this.calculator = calculator;
    }

    public boolean shouldEscalateForFirstResponse(Priority priority, Status status,
                                                  Instant createdAt, Instant firstRespondedAt) {
        return isEligible(priority, status)
                && calculator.isResponseOverdue(priority, createdAt, firstRespondedAt);
    }

    public boolean shouldEscalateForResolution(Priority priority, Status status, Instant createdAt) {
        return isEligible(priority, status)
                && calculator.isResolutionOverdue(priority, createdAt);
    }

    private boolean isEligible(Priority priority, Status status) {
        return ESCALATED_PRIORITIES.contains(priority) && ESCALATABLE_STATUSES.contains(status);
    }
}
