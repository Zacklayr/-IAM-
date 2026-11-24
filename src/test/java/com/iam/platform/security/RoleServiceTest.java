package com.iam.platform.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoleServiceTest {

    private final RoleService service = new RoleService();

    @Test
    void studentCanViewOwnGrades() {
        assertTrue(service.hasAccess(
                Role.STUDENT, "VIEW_OWN_GRADES"
        ));
    }

    @Test
    void studentCannotManageAssignments() {
        assertFalse(service.hasAccess(
                Role.STUDENT, "MANAGE_ASSIGNMENTS"
        ));
    }

    @Test
    void teacherCanGradeStudents() {
        assertTrue(service.hasAccess(
                Role.TEACHER, "GRADE_STUDENTS"
        ));
    }

    @Test
    void teacherCannotManageSystem() {
        assertFalse(service.hasAccess(
                Role.TEACHER, "MANAGE_SYSTEM"
        ));
    }

    @Test
    void adminCanAccessAllResources() {
        assertTrue(service.hasAccess(
                Role.ADMIN, "MANAGE_SYSTEM"
        ));
    }

    @Test
    void shouldRejectNullValues() {
        assertFalse(service.hasAccess(null, "VIEW_OWN_GRADES"));
        assertFalse(service.hasAccess(Role.STUDENT, null));
    }
}