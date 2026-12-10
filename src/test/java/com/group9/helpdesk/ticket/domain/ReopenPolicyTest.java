package com.group9.helpdesk.ticket.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class ReopenPolicyTest {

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
}
