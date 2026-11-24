package com.iam.platform.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class RateLimitServiceTest {

    private final RateLimitService service =
            new RateLimitService(
                    Clock.fixed(
                            Instant.parse("2026-11-24T15:00:00Z"),
                            ZoneOffset.UTC
                    )
            );

    @Test
    void shouldAllowRequestsWithinLimit() {
        for (int i = 0; i < 10; i++) {
            assertTrue(service.allowRequest("user1"));
        }
    }

    @Test
    void shouldRejectRequestAfterLimit() {
        for (int i = 0; i < 10; i++) {
            service.allowRequest("user1");
        }

        assertFalse(service.allowRequest("user1"));
    }

    @Test
    void shouldTrackDifferentUsersSeparately() {
        for (int i = 0; i < 10; i++) {
            service.allowRequest("user1");
        }

        assertTrue(service.allowRequest("user2"));
    }

    @Test
    void shouldRejectEmptyClientId() {
        assertFalse(service.allowRequest(""));
        assertFalse(service.allowRequest(null));
    }

    @Test
    void shouldAllowRequestsForAnotherClient() {
        assertTrue(service.allowRequest("clientA"));
        assertTrue(service.allowRequest("clientB"));
    }
}