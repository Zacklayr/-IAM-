package com.iam.platform.service;

import com.iam.platform.entity.LoginAttempt;
import com.iam.platform.repository.LoginAttemptRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@Transactional
public class AccountLockService {

    private final LoginAttemptRepository loginAttemptRepository;

    @Value("${iam.security.lockout.max-failed-attempts:5}")
    private int maxFailedAttempts;

    @Value("${iam.security.lockout.window-minutes:15}")
    private long windowMinutes;

    @Value("${iam.security.lockout.duration-minutes:15}")
    private long lockDurationMinutes;

    public AccountLockService(
            LoginAttemptRepository loginAttemptRepository) {
        this.loginAttemptRepository = loginAttemptRepository;
    }

    // Сәтсіз кіру әрекетін тіркеу
    public void recordFailure(String username, String ipAddress) {
        loginAttemptRepository.save(
                new LoginAttempt(username, false, ipAddress)
        );
    }

    // Сәтті кіру әрекетін тіркеу
    public void recordSuccess(String username, String ipAddress) {
        loginAttemptRepository.save(
                new LoginAttempt(username, true, ipAddress)
        );
    }

    // Аккаунт бұғатталған ба?
    @Transactional(readOnly = true)
    public boolean isLocked(String username) {

        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime windowStart =
                now.minusMinutes(windowMinutes);

        long failedAttempts =
                loginAttemptRepository
                        .countByUsernameAndSuccessfulFalseAndCreatedAtAfter(
                                username,
                                windowStart
                        );

        if (failedAttempts < maxFailedAttempts) {
            return false;
        }

        return loginAttemptRepository
                .findTopByUsernameAndSuccessfulFalseOrderByCreatedAtDesc(
                        username
                )
                .map(lastFailure -> {
                    OffsetDateTime lockedUntil =
                            lastFailure.getCreatedAt()
                                    .plusMinutes(lockDurationMinutes);

                    return now.isBefore(lockedUntil);
                })
                .orElse(false);
    }

    // Бұғаттаудың аяқталу уақытын алу
    @Transactional(readOnly = true)
    public OffsetDateTime getLockedUntil(String username) {

        if (!isLocked(username)) {
            return null;
        }

        return loginAttemptRepository
                .findTopByUsernameAndSuccessfulFalseOrderByCreatedAtDesc(
                        username
                )
                .map(attempt -> attempt.getCreatedAt()
                        .plusMinutes(lockDurationMinutes))
                .orElse(null);
    }
}
