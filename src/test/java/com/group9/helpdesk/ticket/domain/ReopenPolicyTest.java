package com.group9.helpdesk.ticket.domain;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class ReopenPolicyTest {

    private static final Instant RESOLVED_AT = Instant.parse("2026-12-10T10:00:00Z");

    private final ReopenPolicy policy = new ReopenPolicy();

    @ParameterizedTest
    @CsvSource({
            "0, true",
            "1, true",
            "2, false"
    })
    void canReopenOnlyBelowLimit(int previousReopenCount, boolean expected) {
        assertThat(policy.canReopen(previousReopenCount))
                .isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
            "PT0S,       true",
            "P7D,        true",
            "PT168H1S,   false"
    })
    void reopenIsAllowedOnlyWithinSevenDaysAfterResolution(Duration afterResolution, boolean expected) {
        // Given
        Instant now = RESOLVED_AT.plus(afterResolution);

        // When / Then
        assertThat(policy.isWithinReopenWindow(RESOLVED_AT, now))
                .isEqualTo(expected);
    }
}