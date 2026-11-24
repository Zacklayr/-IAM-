
package com.iam.platform.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class AssignmentSecurityServiceTest {

    private AssignmentSecurityService service;

    private final Instant now =
            Instant.parse("2026-11-24T15:00:00Z");

    @BeforeEach
    void setUp() {
        service = new AssignmentSecurityService(
                Clock.fixed(now, ZoneOffset.UTC)
        );
    }

    @Test
    void shouldAllowSubmissionBeforeDeadline() {
        assertTrue(service.canSubmit(
                "student1",
                now.plusSeconds(3600)
        ));
    }

    @Test
    void shouldRejectSubmissionAfterDeadline() {
        assertFalse(service.canSubmit(
                "student1",
                now.minusSeconds(60)
        ));
    }

    @Test
    void shouldAllowAssignmentSubmission() {
        assertTrue(service.submitAssignment(
                "student1",
                "assignment1",
                now.plusSeconds(3600)
        ));
    }

    @Test
    void shouldRejectDuplicateSubmission() {
        service.submitAssignment(
                "student1",
                "assignment1",
                now.plusSeconds(3600)
        );

        assertFalse(service.submitAssignment(
                "student1",
                "assignment1",
                now.plusSeconds(3600)
        ));
    }

    @Test
    void shouldAllowTeacherToGradeOwnAssignment() {
        assertTrue(service.canGrade(
                Role.TEACHER,
                "teacher1",
                "teacher1"
        ));
    }

    @Test
    void shouldRejectTeacherGradingAnotherTeachersAssignment() {
        assertFalse(service.canGrade(
                Role.TEACHER,
                "teacher1",
                "teacher2"
        ));
    }

    @Test
    void shouldAllowAdminToSetGrade() {
        assertTrue(service.setGrade(
                Role.ADMIN,
                "admin1",
                "teacher1",
                "student1",
                95
        ));

        assertEquals(95, service.getGrade("student1"));
    }
}
