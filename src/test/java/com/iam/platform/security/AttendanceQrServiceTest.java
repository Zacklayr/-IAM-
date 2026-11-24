
package com.iam.platform.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class AttendanceQrServiceTest {

    private AttendanceQrService service;

    private final Instant now =
            Instant.parse("2026-11-24T15:00:00Z");

    @BeforeEach
    void setUp() {
        service = new AttendanceQrService(
                Clock.fixed(now, ZoneOffset.UTC)
        );
    }

    @Test
    void shouldAcceptValidQr() {
        var result = service.validateAttendance(
                "student1",
                "student1",
                "GROUP-A",
                "GROUP-A",
                "token-1",
                now.plusSeconds(300),
                true
        );

        assertEquals(
                AttendanceQrService.AttendanceResult.SUCCESS,
                result
        );
    }

    @Test
    void shouldRejectExpiredQr() {
        var result = service.validateAttendance(
                "student1",
                "student1",
                "GROUP-A",
                "GROUP-A",
                "token-2",
                now.minusSeconds(10),
                true
        );

        assertEquals(
                AttendanceQrService.AttendanceResult.EXPIRED_QR,
                result
        );
    }

    @Test
    void shouldRejectRepeatedQr() {
        service.validateAttendance(
                "student1", "student1",
                "GROUP-A", "GROUP-A",
                "token-3", now.plusSeconds(300), true
        );

        var result = service.validateAttendance(
                "student1", "student1",
                "GROUP-A", "GROUP-A",
                "token-3", now.plusSeconds(300), true
        );

        assertEquals(
                AttendanceQrService.AttendanceResult.ALREADY_USED,
                result
        );
    }

    @Test
    void shouldRejectWrongGroup() {
        var result = service.validateAttendance(
                "student1",
                "student1",
                "GROUP-A",
                "GROUP-B",
                "token-4",
                now.plusSeconds(300),
                true
        );

        assertEquals(
                AttendanceQrService.AttendanceResult.WRONG_GROUP,
                result
        );
    }

    @Test
    void shouldRejectInvalidSignatureAndOtherStudent() {
        var invalidSignature = service.validateAttendance(
                "student1", "student1",
                "GROUP-A", "GROUP-A",
                "token-5", now.plusSeconds(300), false
        );

        var otherStudent = service.validateAttendance(
                "student1", "student2",
                "GROUP-A", "GROUP-A",
                "token-6", now.plusSeconds(300), true
        );

        assertEquals(
                AttendanceQrService.AttendanceResult.INVALID_SIGNATURE,
                invalidSignature
        );

        assertEquals(
                AttendanceQrService.AttendanceResult.STUDENT_MISMATCH,
                otherStudent
        );
    }
}
