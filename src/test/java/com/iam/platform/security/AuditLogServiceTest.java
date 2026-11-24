package com.iam.platform.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuditLogServiceTest {

    private final AuditLogService auditLogService =
            new AuditLogService();

    @Test
    void shouldRecordSecurityEvent() {
        auditLogService.logEvent(
                "student",
                "LOGIN",
                "SUCCESS"
        );

        assertEquals(1, auditLogService.getAllEvents().size());
    }

    @Test
    void shouldRecordFailedLogin() {
        auditLogService.logEvent(
                "student",
                "LOGIN",
                "FAILED"
        );

        var event = auditLogService.getAllEvents().get(0);

        assertEquals("FAILED", event.status());
    }

    @Test
    void shouldFindEventsByUsername() {
        auditLogService.logEvent("student1", "LOGIN", "SUCCESS");
        auditLogService.logEvent("student2", "LOGIN", "FAILED");

        assertEquals(
                1,
                auditLogService.getEventsByUsername("student1").size()
        );
    }

    @Test
    void shouldReturnEmptyListForUnknownUser() {
        assertTrue(
                auditLogService
                        .getEventsByUsername("unknown")
                        .isEmpty()
        );
    }

    @Test
    void shouldStoreEventTimestamp() {
        auditLogService.logEvent("student", "MFA", "SUCCESS");

        var event = auditLogService.getAllEvents().get(0);

        assertNotNull(event.timestamp());
    }
}