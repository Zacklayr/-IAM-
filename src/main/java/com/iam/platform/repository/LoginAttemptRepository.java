package com.iam.platform.repository;

import com.iam.platform.entity.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface LoginAttemptRepository
        extends JpaRepository<LoginAttempt, Long> {

    long countByUsernameAndSuccessfulFalseAndCreatedAtAfter(
            String username,
            OffsetDateTime time
    );

    Optional<LoginAttempt>
    findTopByUsernameAndSuccessfulFalseOrderByCreatedAtDesc(
            String username
    );
}
