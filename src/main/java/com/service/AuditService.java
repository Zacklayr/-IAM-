package com.iam.platform.service;

import com.iam.platform.entity.AuditLog;
import com.iam.platform.repository.AuditLogRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    // Жаңа әрекетті журналға жазу
    public AuditLog logAction(
            String actorUsername,
            String action,
            String resourceType,
            String resourceId,
            String details,
            String ipAddress) {

        AuditLog auditLog = new AuditLog(
                actorUsername,
                action,
                resourceType,
                resourceId,
                details,
                ipAddress
        );

        return auditLogRepository.save(auditLog);
    }

    // Соңғы 100 әрекетті алу
    @Transactional(readOnly = true)
    public List<AuditLog> getRecentLogs() {
        return auditLogRepository
                .findTop100ByOrderByCreatedAtDesc();
    }

    // Белгілі пайдаланушының әрекеттерін алу
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsByUsername(String username) {
        return auditLogRepository
                .findByActorUsernameOrderByCreatedAtDesc(username);
    }

    // Әрекет түрі бойынша іздеу
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsByAction(String action) {
        return auditLogRepository
                .findByActionOrderByCreatedAtDesc(action);
    }
}
