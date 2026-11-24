
package com.iam.platform.security;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AssignmentSecurityService {

    private final Clock clock;

    private final Map<String, String> submissions =
            new ConcurrentHashMap<>();

    private final Map<String, Integer> grades =
            new ConcurrentHashMap<>();

    public AssignmentSecurityService() {
        this(Clock.systemUTC());
    }

    AssignmentSecurityService(Clock clock) {
        this.clock = clock;
    }

    public boolean canSubmit(
            String studentId,
            Instant deadline
    ) {
        if (studentId == null || studentId.isBlank()
                || deadline == null) {
            return false;
        }

        return clock.instant().isBefore(deadline);
    }

    public boolean submitAssignment(
            String studentId,
            String assignmentId,
            Instant deadline
    ) {
        if (studentId == null || studentId.isBlank()
                || assignmentId == null || assignmentId.isBlank()
                || !canSubmit(studentId, deadline)) {
            return false;
        }

        String key = assignmentId + ":" + studentId;

        return submissions.putIfAbsent(key, "SUBMITTED") == null;
    }

    public boolean canGrade(
            Role role,
            String teacherId,
            String assignmentOwnerId
    ) {
        if (role == null || teacherId == null
                || assignmentOwnerId == null) {
            return false;
        }

        return role == Role.ADMIN
                || (role == Role.TEACHER
                && teacherId.equals(assignmentOwnerId));
    }

    public boolean setGrade(
            Role role,
            String teacherId,
            String assignmentOwnerId,
            String studentId,
            int grade
    ) {
        if (!canGrade(role, teacherId, assignmentOwnerId)
                || studentId == null || studentId.isBlank()
                || grade < 0 || grade > 100) {
            return false;
        }

        grades.put(studentId, grade);
        return true;
    }

    public Integer getGrade(String studentId) {
        if (studentId == null) {
            return null;
        }

        return grades.get(studentId);
    }
}
