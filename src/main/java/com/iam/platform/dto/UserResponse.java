package com.iam.platform.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record UserResponse(
        Long id,
        String username,
        String email,
        String firstName,
        String lastName,
        String status,
        Boolean mfaEnabled,
        OffsetDateTime createdAt,
        List<String> roles
) {
}
