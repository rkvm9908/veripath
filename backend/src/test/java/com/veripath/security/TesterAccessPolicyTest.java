
package com.veripath.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TesterAccessPolicyTest {

    @Test
    void shouldAllowConfiguredEmailIgnoringCaseAndWhitespace() {
        TesterAccessPolicy policy = new TesterAccessPolicy(
                " Tester@Example.com , second@example.com "
        );

        assertTrue(policy.isAllowed("tester@example.com"));
        assertTrue(policy.isAllowed(" TESTER@example.com "));
        assertTrue(policy.isAllowed("second@example.com"));
    }

    @Test
    void shouldRejectEmailNotInAllowlist() {
        TesterAccessPolicy policy = new TesterAccessPolicy(
                "approved@example.com"
        );

        assertFalse(policy.isAllowed("outsider@example.com"));
    }

    @Test
    void shouldFailClosedWhenAllowlistIsEmpty() {
        TesterAccessPolicy policy = new TesterAccessPolicy("");

        assertFalse(policy.isAllowed("tester@example.com"));
    }

    @Test
    void shouldFailClosedWhenAllowlistContainsOnlyWhitespace() {
        TesterAccessPolicy policy = new TesterAccessPolicy(" , , ");

        assertFalse(policy.isAllowed("tester@example.com"));
    }

    @Test
    void shouldRejectNullOrBlankEmail() {
        TesterAccessPolicy policy = new TesterAccessPolicy(
                "tester@example.com"
        );

        assertFalse(policy.isAllowed(null));
        assertFalse(policy.isAllowed(""));
        assertFalse(policy.isAllowed("   "));
    }
}
