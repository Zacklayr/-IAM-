package com.iam.platform.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AbacServiceTest {

    private final AbacService service = new AbacService();

    @Test
    void studentCanViewOwnGrade() {
        assertTrue(service.canViewGrade(
                "student1", "student1", Role.STUDENT
        ));
    }

    @Test
    void studentCannotViewAnotherStudentsGrade() {
        assertFalse(service.canViewGrade(
                "student1", "student2", Role.STUDENT
        ));
    }

    @Test
    void adminCanViewAnyGrade() {
        assertTrue(service.canViewGrade(
                "admin", "student1", Role.ADMIN
        ));
    }

    @Test
    void teacherCanGradeStudentFromOwnGroup() {
        assertTrue(service.canGradeStudent(
                Role.TEACHER, "groupA", "groupA"
        ));
    }

    @Test
    void teacherCannotGradeStudentFromAnotherGroup() {
        assertFalse(service.canGradeStudent(
                Role.TEACHER, "groupA", "groupB"
        ));
    }

    @Test
    void adminCanGradeAnyStudent() {
        assertTrue(service.canGradeStudent(
                Role.ADMIN, "groupA", "groupB"
        ));
    }

    @Test
    void teacherCanEditOwnAssignment() {
        assertTrue(service.canEditAssignment(
                Role.TEACHER, "teacher1", "teacher1"
        ));
    }

    @Test
    void teacherCannotEditAnotherTeachersAssignment() {
        assertFalse(service.canEditAssignment(
                Role.TEACHER, "teacher1", "teacher2"
        ));
    }

    @Test
    void shouldRejectNullAttributes() {
        assertFalse(service.canViewGrade(
                null, "student1", Role.STUDENT
        ));

        assertFalse(service.canGradeStudent(
                Role.TEACHER, null, "groupA"
        ));
    }
}