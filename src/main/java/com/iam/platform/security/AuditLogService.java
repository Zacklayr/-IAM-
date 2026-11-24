package com.iam.platform.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class AuditLogService {

    private final List<AuditEvent> events =
            new CopyOnWriteArrayList<>();

    public void logEvent(
            String username,
            String action,
            String status
    ) {
        AuditEvent event = new AuditEvent(
                username,
                action,
                status,
                Instant.now()
        );

        events.add(event);
    }

    public List<AuditEvent> getAllEvents() {
        return List.copyOf(events);
    }

    public List<AuditEvent> getEventsByUsername(
            String username
    ) {
        return events.stream()
                .filter(event ->
                        event.username().equals(username))
                .toList();
    }

    public record AuditEvent(
            String username,
            String action,
            String status,
            Instant timestamp
    ) {}
}