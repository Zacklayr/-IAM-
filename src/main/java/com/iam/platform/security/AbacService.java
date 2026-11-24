package com.iam.platform.security;

import org.springframework.stereotype.Service;

@Service
public class AbacService {

    public boolean canViewGrade(
            String currentUserId,
            String gradeOwnerId,
            Role role
    ) {
        if (currentUserId == null || gradeOwnerId == null || role == null) {
            return false;
        }

        if (role == Role.ADMIN) {
            return true;
        }

        return role == Role.STUDENT
                && currentUserId.equals(gradeOwnerId);
    }

    public boolean canGradeStudent(
            Role role,
            String teacherGroup,
            String studentGroup
    ) {
        if (role == null
                || teacherGroup == null
                || studentGroup == null) {
            return false;
        }

        return role == Role.ADMIN
                || (role == Role.TEACHER
                && teacherGroup.equals(studentGroup));
    }

    public boolean canEditAssignment(
            Role role,
            String currentTeacherId,
            String assignmentOwnerId
    ) {
        if (role == null
                || currentTeacherId == null
                || assignmentOwnerId == null) {
            return false;
        }

        return role == Role.ADMIN
                || (role == Role.TEACHER
                && currentTeacherId.equals(assignmentOwnerId));
    }
}