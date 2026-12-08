package com.iam.platform.dto;

import java.time.OffsetDateTime;
import java.util.Set;

public record UserResponse(
        Long id,
        String username,
        String email,
        String firstName,
        String lastName,
        String status,
        Boolean mfaEnabled,
        OffsetDateTime createdAt,
        Set<String> roles
) {
}

