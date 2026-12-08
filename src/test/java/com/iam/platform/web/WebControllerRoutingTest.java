package com.iam.platform.web;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.ui.ExtendedModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WebControllerRoutingTest {

    private final WebController controller = new WebController();

    @Test
    void routesEachImplementedDashboardToItsRoleLandingPage() {
        assertEquals(
                "redirect:/student/dashboard",
                controller.dashboard(authenticatedAs("ROLE_STUDENT"))
        );
        assertEquals(
                "redirect:/teacher/dashboard",
                controller.dashboard(authenticatedAs("ROLE_TEACHER"))
        );
        assertEquals(
                "redirect:/admin/dashboard",
                controller.dashboard(authenticatedAs("ROLE_SYSTEM_ADMIN"))
        );
    }

    @Test
    void sendsOtherAuthenticatedRolesToTheirOwnDashboardShell() {
        TestingAuthenticationToken auditor = authenticatedAs("ROLE_AUDITOR");
        ExtendedModelMap model = new ExtendedModelMap();

        assertEquals("common/role-dashboard", controller.roleDashboard(model, auditor, auditor));
        assertEquals("AUDITOR", model.get("roleName"));
        assertEquals(Boolean.TRUE, model.get("auditAccess"));
    }

    @Test
    void sendsAnonymousUsersToLogin() {
        assertEquals("redirect:/auth/login", controller.dashboard(null));
        assertEquals("redirect:/auth/login", controller.roleDashboard(new ExtendedModelMap(), null, null));
    }

    private TestingAuthenticationToken authenticatedAs(String authority) {
        return new TestingAuthenticationToken("test-user", "password", authority);
    }
}
