package com.group9.helpdesk.ticket.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReopenPolicyTest {

    private final ReopenPolicy policy = new ReopenPolicy();

    @Test
    void firstReopenIsAllowed() {
        assertTrue(policy.canReopen(0));
    }

    @Test
    void secondReopenIsAllowed() {
        assertTrue(policy.canReopen(1));
    }

    @Test
    void thirdReopenIsRejected() {
        assertFalse(policy.canReopen(2));
    }
}
