package com.iam.platform.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class LoginAttemptServiceTest {

    private final LoginAttemptService service =
            new LoginAttemptService(
                    Clock.fixed(
                            Instant.parse("2026-11-24T15:00:00Z"),
                            ZoneOffset.UTC
                    )
            );

    @Test
    void shouldNotBlockBeforeFiveFailedAttempts() {
        for (int i = 0; i < 4; i++) {
            service.recordFailedAttempt("student");
        }

        assertFalse(service.isBlocked("student"));
    }

    @Test
    void shouldBlockAfterFiveFailedAttempts() {
        for (int i = 0; i < 5; i++) {
            service.recordFailedAttempt("student");
        }

        assertTrue(service.isBlocked("student"));
    }

    @Test
    void shouldResetAttemptsAfterSuccessfulLogin() {
        for (int i = 0; i < 4; i++) {
            service.recordFailedAttempt("student");
        }

        service.recordSuccessfulLogin("student");

        assertFalse(service.isBlocked("student"));
    }

    @Test
    void shouldReturnRemainingLockTime() {
        for (int i = 0; i < 5; i++) {
            service.recordFailedAttempt("student");
        }

        assertEquals(
                900,
                service.getRemainingLockTimeSeconds("student")
        );
    }

    @Test
    void shouldHandleUsernameCaseInsensitively() {
        for (int i = 0; i < 5; i++) {
            service.recordFailedAttempt("Student");
        }

        assertTrue(service.isBlocked("STUDENT"));
    }
}