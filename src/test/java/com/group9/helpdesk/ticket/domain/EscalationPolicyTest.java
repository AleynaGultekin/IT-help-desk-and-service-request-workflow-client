package com.group9.helpdesk.ticket.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class EscalationPolicyTest {
    private static final Instant CREATED_AT = Instant.parse("2026-12-09T10:00:00Z");

    private EscalationPolicy policyAt(String now) {
        Clock clock = Clock.fixed(Instant.parse(now), ZoneOffset.UTC);
        return new EscalationPolicy(new DeadlineCalculator(clock));
    }

    @Test
    void unansweredHighTicketIsEscalatedOneSecondAfterFirstResponseDeadline() {
        // Given: a High ticket created at 10:00 (deadline 14:00), nobody assigned it
        EscalationPolicy policy = policyAt("2026-12-09T14:00:01Z");

        // When
        boolean escalate = policy.shouldEscalateForFirstResponse(Priority.HIGH, Status.NEW, CREATED_AT, null);

        // Then
        assertThat(escalate).isTrue();
    }

    @Test
    void unansweredMediumTicketIsNotEscalatedAfterFirstResponseDeadline() {
        // Given: a Medium ticket created at 10:00 (deadline 18:00), nobody assigned it
        EscalationPolicy policy = policyAt("2026-12-09T18:00:01Z");

        // When
        boolean escalate = policy.shouldEscalateForFirstResponse(Priority.MEDIUM, Status.NEW, CREATED_AT, null);

        // Then
        assertThat(escalate).isFalse();
    }

    @Test
    void cancelledHighTicketIsNotEscalatedAfterFirstResponseDeadline() {
        // Given: a High ticket created at 10:00 (deadline 14:00), cancelled before anyone assigned it
        EscalationPolicy policy = policyAt("2026-12-09T14:00:01Z");

        // When
        boolean escalate = policy.shouldEscalateForFirstResponse(Priority.HIGH, Status.CANCELLED, CREATED_AT, null);

        // Then
        assertThat(escalate).isFalse();
    }

    @Test
    void unansweredHighTicketIsNotEscalatedExactlyAtFirstResponseDeadline() {
        // Given: exactly 14:00:00 (E9: only strictly after the deadline)
        EscalationPolicy policy = policyAt("2026-12-09T14:00:00Z");

        // When
        boolean escalate = policy.shouldEscalateForFirstResponse(Priority.HIGH, Status.NEW, CREATED_AT, null);

        // Then
        assertThat(escalate).isFalse();
    }

    @Test
    void unansweredCriticalTicketIsEscalatedOneSecondAfterFirstResponseDeadline() {
        // Given: a Critical ticket created at 10:00 (deadline 11:00)
        EscalationPolicy policy = policyAt("2026-12-09T11:00:01Z");

        // When
        boolean escalate = policy.shouldEscalateForFirstResponse(Priority.CRITICAL, Status.NEW, CREATED_AT, null);

        // Then
        assertThat(escalate).isTrue();
    }

    @Test
    void highTicketAssignedBeforeTheDeadlineIsNotEscalated() {
        // Given: assigned (first response) at 13:30, now 14:00:01
        EscalationPolicy policy = policyAt("2026-12-09T14:00:01Z");
        Instant firstRespondedAt = Instant.parse("2026-12-09T13:30:00Z");

        // When
        boolean escalate = policy.shouldEscalateForFirstResponse(Priority.HIGH, Status.ASSIGNED, CREATED_AT, firstRespondedAt);

        // Then
        assertThat(escalate).isFalse();
    }

    @Test
    void highTicketInProgressIsEscalatedOneSecondAfterResolutionDeadline() {
        // Given: a High ticket created at 10:00 (resolution deadline 10:00 the next day), still In Progress
        EscalationPolicy policy = policyAt("2026-12-10T10:00:01Z");

        // When
        boolean escalate = policy.shouldEscalateForResolution(Priority.HIGH, Status.IN_PROGRESS, CREATED_AT);

        // Then
        assertThat(escalate).isTrue();
    }

    @Test
    void highTicketOnHoldIsNotEscalatedAfterResolutionDeadline() {
        // Given: a High ticket created at 10:00, waiting for the requester when the resolution deadline passes
        EscalationPolicy policy = policyAt("2026-12-10T10:00:01Z");

        // When
        boolean escalate = policy.shouldEscalateForResolution(Priority.HIGH, Status.ON_HOLD, CREATED_AT);

        // Then
        assertThat(escalate).isFalse();
    }

    @Test
    void mediumTicketInProgressIsNotEscalatedAfterResolutionDeadline() {
        // Given: a Medium ticket created at 10:00 (resolution deadline 12 Dec 10:00), still In Progress
        EscalationPolicy policy = policyAt("2026-12-12T10:00:01Z");

        // When
        boolean escalate = policy.shouldEscalateForResolution(Priority.MEDIUM, Status.IN_PROGRESS, CREATED_AT);

        // Then
        assertThat(escalate).isFalse();
    }

    @Test
    void resolvedHighTicketIsNotEscalatedAfterResolutionDeadline() {
        // Given: a High ticket created at 10:00 that was resolved before its resolution deadline (10:00 the next day)
        EscalationPolicy policy = policyAt("2026-12-10T10:00:01Z");

        // When
        boolean escalate = policy.shouldEscalateForResolution(Priority.HIGH, Status.RESOLVED, CREATED_AT);

        // Then
        assertThat(escalate).isFalse();
    }

    @Test
    void highTicketIsNotEscalatedExactlyAtResolutionDeadline() {
        // Given: exactly 10:00:00 the next day (E9)
        EscalationPolicy policy = policyAt("2026-12-10T10:00:00Z");

        // When
        boolean escalate = policy.shouldEscalateForResolution(Priority.HIGH, Status.IN_PROGRESS, CREATED_AT);

        // Then
        assertThat(escalate).isFalse();
    }

    @Test
    void criticalTicketIsEscalatedOneSecondAfterResolutionDeadline() {
        // Given: a Critical ticket created at 10:00 (resolution deadline 18:00)
        EscalationPolicy policy = policyAt("2026-12-09T18:00:01Z");

        // When
        boolean escalate = policy.shouldEscalateForResolution(Priority.CRITICAL, Status.IN_PROGRESS, CREATED_AT);

        // Then
        assertThat(escalate).isTrue();
    }

    @Test
    void lateFirstResponseDoesNotRemoveTheFirstResponseEscalation() {
        // Given: a High ticket assigned only at 14:30 (deadline 14:00), now 15:00 (SR-24)
        EscalationPolicy policy = policyAt("2026-12-09T15:00:00Z");
        Instant firstRespondedAt = Instant.parse("2026-12-09T14:30:00Z");

        // When
        boolean escalate = policy.shouldEscalateForFirstResponse(Priority.HIGH, Status.ASSIGNED, CREATED_AT, firstRespondedAt);

        // Then
        assertThat(escalate).isTrue();
    }

    @Test
    void highTicketOnHoldIsNotEscalatedForALateFirstResponse() {
        // Given: first response at 14:30 (deadline 14:00), the ticket is On Hold at 15:00 (SR-21, E8)
        EscalationPolicy policy = policyAt("2026-12-09T15:00:00Z");
        Instant firstRespondedAt = Instant.parse("2026-12-09T14:30:00Z");

        // When
        boolean escalate = policy.shouldEscalateForFirstResponse(Priority.HIGH, Status.ON_HOLD, CREATED_AT, firstRespondedAt);

        // Then
        assertThat(escalate).isFalse();
    }
}
