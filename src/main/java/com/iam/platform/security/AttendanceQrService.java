
package com.iam.platform.security;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AttendanceQrService {

    private final Clock clock;

    private final Set<String> usedTokens =
            ConcurrentHashMap.newKeySet();

    public AttendanceQrService() {
        this(Clock.systemUTC());
    }

    AttendanceQrService(Clock clock) {
        this.clock = clock;
    }

    public AttendanceResult validateAttendance(
            String authenticatedStudentId,
            String requestedStudentId,
            String studentGroup,
            String qrGroup,
            String tokenId,
            Instant expiresAt,
            boolean signatureValid
    ) {
        if (authenticatedStudentId == null
                || requestedStudentId == null
                || studentGroup == null
                || qrGroup == null
                || tokenId == null
                || tokenId.isBlank()
                || expiresAt == null) {
            return AttendanceResult.INVALID_DATA;
        }

        if (!signatureValid) {
            return AttendanceResult.INVALID_SIGNATURE;
        }

        if (!authenticatedStudentId.equals(requestedStudentId)) {
            return AttendanceResult.STUDENT_MISMATCH;
        }

        if (!studentGroup.equals(qrGroup)) {
            return AttendanceResult.WRONG_GROUP;
        }

        if (!clock.instant().isBefore(expiresAt)) {
            return AttendanceResult.EXPIRED_QR;
        }

        if (!usedTokens.add(tokenId)) {
            return AttendanceResult.ALREADY_USED;
        }

        return AttendanceResult.SUCCESS;
    }

    public enum AttendanceResult {
        SUCCESS,
        INVALID_DATA,
        INVALID_SIGNATURE,
        STUDENT_MISMATCH,
        WRONG_GROUP,
        EXPIRED_QR,
        ALREADY_USED
    }
}
