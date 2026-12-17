package com.group9.helpdesk.ticket.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class DeadlineCalculatorTest {
    private static final Instant CREATED_AT = Instant.parse("2026-12-09T10:00:00Z");

    @Test
    void highPriorityResponseDeadlineIsFourHoursAfterCreation() {
        // Given
        Clock clock = Clock.fixed(CREATED_AT, ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        // When
        Instant deadline = calculator.responseDeadline(Priority.HIGH, CREATED_AT);

        // Then
        assertThat(deadline).isEqualTo(Instant.parse("2026-12-09T14:00:00Z"));
    }

    @Test
    void highPriorityTicketIsOverdueOneSecondAfterResponseDeadline() {
        // Given
        Clock clock = Clock.fixed(Instant.parse("2026-12-09T14:00:01Z"), ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        // When
        boolean overdue = calculator.isResponseOverdue(Priority.HIGH, CREATED_AT);

        // Then
        assertThat(overdue).isTrue();
    }

    @Test
    void highPriorityTicketIsNotOverdueExactlyAtResponseDeadline() {
        // Given
        Clock clock = Clock.fixed(Instant.parse("2026-12-09T14:00:00Z"), ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        // When
        boolean overdue = calculator.isResponseOverdue(Priority.HIGH, CREATED_AT);

        // Then
        assertThat(overdue).isFalse();
    }

    @Test
    void criticalPriorityResponseDeadlineIsOneHourAfterCreation() {
        // Given
        Clock clock = Clock.fixed(CREATED_AT, ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        // When
        Instant deadline = calculator.responseDeadline(Priority.CRITICAL, CREATED_AT);

        // Then
        assertThat(deadline).isEqualTo(Instant.parse("2026-12-09T11:00:00Z"));
    }

    @Test
    void mediumPriorityResponseDeadlineIsEightHoursAfterCreation() {
        // Given
        Clock clock = Clock.fixed(CREATED_AT, ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        // When
        Instant deadline = calculator.responseDeadline(Priority.MEDIUM, CREATED_AT);

        // Then
        assertThat(deadline).isEqualTo(Instant.parse("2026-12-09T18:00:00Z"));
    }

    @Test
    void lowPriorityResponseDeadlineIsTwentyFourHoursAfterCreation() {
        // Given
        Clock clock = Clock.fixed(CREATED_AT, ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        // When
        Instant deadline = calculator.responseDeadline(Priority.LOW, CREATED_AT);

        // Then
        assertThat(deadline).isEqualTo(Instant.parse("2026-12-10T10:00:00Z"));
    }

    @Test
    void highPriorityTicketAnsweredBeforeDeadlineIsNotOverdueAfterDeadline() {
        // Given: answered at 13:00, deadline 14:00, now 15:00
        Clock clock = Clock.fixed(Instant.parse("2026-12-09T15:00:00Z"), ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);
        Instant firstRespondedAt = Instant.parse("2026-12-09T13:00:00Z");

        // When
        boolean overdue = calculator.isResponseOverdue(Priority.HIGH, CREATED_AT,firstRespondedAt);

        // Then
        assertThat(overdue).isFalse();
    }

    @Test
    void highPriorityTicketAnsweredExactlyAtDeadlineIsNotOverdue() {
        // Given: answered at 14:00:00 (deadline), now 15:00
        Clock clock = Clock.fixed(Instant.parse("2026-12-09T15:00:00Z"), ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);
        Instant firstRespondedAt = Instant.parse("2026-12-09T14:00:00Z");

        // When
        boolean overdue = calculator.isResponseOverdue(Priority.HIGH, CREATED_AT, firstRespondedAt);

        // Then
        assertThat(overdue).isFalse();
    }

    @Test
    void highPriorityTicketAnsweredOneSecondLateIsOverdue() {
        // Given: answered at 14:00:01, now 15:00
        Clock clock = Clock.fixed(Instant.parse("2026-12-09T15:00:00Z"), ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);
        Instant firstRespondedAt = Instant.parse("2026-12-09T14:00:01Z");

        // When
        boolean overdue = calculator.isResponseOverdue(Priority.HIGH, CREATED_AT, firstRespondedAt);

        // Then
        assertThat(overdue).isTrue();
    }

    @Test
    void highPriorityResolutionDeadlineIsTwentyFourHoursAfterCreation() {
        // Given
        Clock clock = Clock.fixed(CREATED_AT, ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        // When
        Instant deadline = calculator.resolutionDeadline(Priority.HIGH, CREATED_AT);

        // Then
        assertThat(deadline).isEqualTo(Instant.parse("2026-12-10T10:00:00Z"));
    }

    @Test
    void criticalPriorityResolutionDeadlineIsEightHoursAfterCreation() {
        // Given
        Clock clock = Clock.fixed(CREATED_AT, ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        // When
        Instant deadline = calculator.resolutionDeadline(Priority.CRITICAL, CREATED_AT);

        // Then
        assertThat(deadline).isEqualTo(Instant.parse("2026-12-09T18:00:00Z"));
    }

    @Test
    void mediumPriorityResolutionDeadlineIsSeventyTwoHoursAfterCreation() {
        // Given
        Clock clock = Clock.fixed(CREATED_AT, ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        // When
        Instant deadline = calculator.resolutionDeadline(Priority.MEDIUM, CREATED_AT);

        // Then
        assertThat(deadline).isEqualTo(Instant.parse("2026-12-12T10:00:00Z"));
    }

    @Test
    void lowPriorityResolutionDeadlineIsOneHundredTwentyHoursAfterCreation() {
        // Given
        Clock clock = Clock.fixed(CREATED_AT, ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        // When
        Instant deadline = calculator.resolutionDeadline(Priority.LOW, CREATED_AT);

        // Then
        assertThat(deadline).isEqualTo(Instant.parse("2026-12-14T10:00:00Z"));
    }
}
