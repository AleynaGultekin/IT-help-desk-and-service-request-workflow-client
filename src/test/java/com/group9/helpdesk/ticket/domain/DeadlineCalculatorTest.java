package com.group9.helpdesk.ticket.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
class DeadlineCalculatorTest {

    @Test
    void highPriorityResponseDeadlineIsFourHoursAfterCreation() {
        // Given
        Instant createdAt = Instant.parse("2026-12-09T10:00:00Z");   
        Clock clock = Clock.fixed(createdAt, ZoneOffset.UTC);           
        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        // When
        Instant deadline = calculator.responseDeadline(Priority.HIGH, createdAt);   

        // Then
        assertThat(deadline).isEqualTo(Instant.parse("2026-12-09T14:00:00Z"));     
    }

    @Test
    void highPriorityTicketIsOverdueOneSecondAfterResponseDeadline() {
        // Given
        Instant createdAt = Instant.parse("2026-12-09T10:00:00Z");
        Clock clock = Clock.fixed(Instant.parse("2026-12-09T14:00:01Z"), ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        // When
        boolean overdue = calculator.isResponseOverdue(Priority.HIGH, createdAt);

        // Then
        assertThat(overdue).isTrue();
    }
@Test
    void highPriorityTicketIsNotOverdueExactlyAtResponseDeadline() {
        // Given
        Instant createdAt = Instant.parse("2026-12-09T10:00:00Z");
        Clock clock = Clock.fixed(Instant.parse("2026-12-09T14:00:00Z"), ZoneOffset.UTC);
        DeadlineCalculator calculator = new DeadlineCalculator(clock);

        // When
        boolean overdue = calculator.isResponseOverdue(Priority.HIGH, createdAt);

        // Then
        assertThat(overdue).isFalse();
    }
}
