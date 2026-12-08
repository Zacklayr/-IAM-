package com.iam.platform.controller;

import com.iam.platform.entity.AuditLog;
import com.iam.platform.service.AuditService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@PreAuthorize("hasAnyAuthority('ROLE_SYSTEM_ADMIN', 'ROLE_SECURITY_ADMIN', 'ROLE_AUDITOR')")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    // Соңғы 100 әрекет
    @GetMapping
    public ResponseEntity<List<AuditLog>> getRecentLogs() {
        return ResponseEntity.ok(
                auditService.getRecentLogs()
        );
    }

    // Пайдаланушы бойынша іздеу
    @GetMapping("/user/{username}")
    public ResponseEntity<List<AuditLog>> getLogsByUsername(
            @PathVariable String username) {

        return ResponseEntity.ok(
                auditService.getLogsByUsername(username)
        );
    }

    // Әрекет түрі бойынша іздеу
    @GetMapping("/action/{action}")
    public ResponseEntity<List<AuditLog>> getLogsByAction(
            @PathVariable String action) {

        return ResponseEntity.ok(
                auditService.getLogsByAction(action)
        );
    }
}
