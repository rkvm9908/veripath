package com.veripath.detection;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DetectionRateLimiterTest {

    private final DetectionRateLimiter limiter =
            new DetectionRateLimiter();

    @Test
    void shouldAllowFiveRequestsWithinWindow() {

        UUID userId = UUID.randomUUID();

        for (int i = 0; i < 5; i++) {
            assertTrue(limiter.allow(userId));
        }
    }

    @Test
    void shouldRejectSixthRequestWithinWindow() {

        UUID userId = UUID.randomUUID();

        for (int i = 0; i < 5; i++) {
            assertTrue(limiter.allow(userId));
        }

        assertFalse(limiter.allow(userId));
    }

    @Test
    void shouldMaintainSeparateLimitsForDifferentUsers() {

        UUID firstUser = UUID.randomUUID();
        UUID secondUser = UUID.randomUUID();

        for (int i = 0; i < 5; i++) {
            assertTrue(limiter.allow(firstUser));
        }

        assertFalse(limiter.allow(firstUser));
        assertTrue(limiter.allow(secondUser));
    }

    @Test
    void shouldRejectNullUserId() {
        assertFalse(limiter.allow(null));
    }
}