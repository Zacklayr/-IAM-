package com.iam.platform.controller;

import com.iam.platform.security.SecurityConfig;
import com.iam.platform.entity.AuditLog;
import com.iam.platform.service.AuditService;
import com.iam.platform.security.JwtService;
import com.iam.platform.security.JwtAuthenticationFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuditController.class)
@Import({SecurityConfig.class, AuditControllerSecurityTest.TestBeans.class})
class AuditControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(authorities = "ROLE_AUDITOR")
    void allowsAuditorToReadAuditLogs() throws Exception {
        mockMvc.perform(get("/api/audit"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "ROLE_STUDENT")
    void deniesStudentAccessToAuditLogs() throws Exception {
        mockMvc.perform(get("/api/audit"))
                .andExpect(status().isForbidden());
    }

    @TestConfiguration
    static class TestBeans {

        @Bean
        JwtService jwtService() {
            return new JwtService(
                    "ThisIsATestSecretKeyForJwtTesting123456789",
                    900000);
        }

        @Bean
        JwtAuthenticationFilter jwtAuthenticationFilter(JwtService jwtService) {
            return new JwtAuthenticationFilter(jwtService);
        }

        @Bean
        AuditService auditService() {
            return new AuditService(null) {
                @Override
                public List<AuditLog> getRecentLogs() {
                    return List.of();
                }
            };
        }
    }
}
