package com.iam.platform.security;

import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class RoleService {

    public boolean hasAccess(Role role, String resource) {

        if (role == null || resource == null) {
            return false;
        }

        if (role == Role.ADMIN) {
            return true;
        }

        return switch (role) {
            case STUDENT -> Set.of(
                    "VIEW_OWN_ASSIGNMENTS",
                    "VIEW_OWN_GRADES",
                    "SUBMIT_ASSIGNMENTS",
                    "VIEW_OWN_ATTENDANCE"
            ).contains(resource);

            case TEACHER -> Set.of(
                    "VIEW_ASSIGNMENTS",
                    "MANAGE_ASSIGNMENTS",
                    "GRADE_STUDENTS",
                    "VIEW_ATTENDANCE"
            ).contains(resource);

            case ADMIN -> true;
        };
    }
}