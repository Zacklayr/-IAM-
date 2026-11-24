package com.iam.platform.security;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration LOCK_DURATION =
            Duration.ofMinutes(15);

    private final ConcurrentHashMap<String, Attempt> attempts =
            new ConcurrentHashMap<>();

    private final Clock clock;

    public LoginAttemptService() {
        this(Clock.systemUTC());
    }

    LoginAttemptService(Clock clock) {
        this.clock = clock;
    }

    // Проверяет, заблокирован ли аккаунт
    public synchronized boolean isBlocked(String username) {
        String key = normalize(username);
        Attempt attempt = attempts.get(key);

        if (attempt == null || attempt.lockedUntil == null) {
            return false;
        }

        if (clock.instant().isBefore(attempt.lockedUntil)) {
            return true;
        }

        // Время блокировки закончилось
        attempts.remove(key);
        return false;
    }

    // Записывает неудачную попытку входа
    public synchronized void recordFailedAttempt(String username) {
        String key = normalize(username);

        if (isBlocked(key)) {
            return;
        }

        Attempt attempt = attempts.computeIfAbsent(
                key, ignored -> new Attempt()
        );

        attempt.failedAttempts++;

        if (attempt.failedAttempts >= MAX_ATTEMPTS) {
            attempt.lockedUntil = clock.instant().plus(LOCK_DURATION);
        }
    }

    // Сбрасывает ошибки после успешного входа
    public synchronized void recordSuccessfulLogin(String username) {
        attempts.remove(normalize(username));
    }

    // Возвращает оставшееся время блокировки в секундах
    public synchronized long getRemainingLockTimeSeconds(
            String username
    ) {
        String key = normalize(username);

        if (!isBlocked(key)) {
            return 0;
        }

        Instant lockedUntil = attempts.get(key).lockedUntil;

        return Math.max(
                0,
                Duration.between(clock.instant(), lockedUntil).toSeconds()
        );
    }

    private String normalize(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "Username cannot be empty"
            );
        }

        return username.trim().toLowerCase();
    }

    private static class Attempt {
        private int failedAttempts;
        private Instant lockedUntil;
    }
}