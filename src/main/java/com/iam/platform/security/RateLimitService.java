
package com.iam.platform.security;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {

    private static final int MAX_REQUESTS = 10;
    private static final long WINDOW_SECONDS = 60;

    private final ConcurrentHashMap<String, RequestWindow> clients =
            new ConcurrentHashMap<>();

    private final Clock clock;

    public RateLimitService() {
        this(Clock.systemUTC());
    }

    RateLimitService(Clock clock) {
        this.clock = clock;
    }

    public synchronized boolean allowRequest(String clientId) {
        if (clientId == null || clientId.isBlank()) {
            return false;
        }

        Instant now = clock.instant();
        RequestWindow window = clients.get(clientId);

        if (window == null ||
                now.getEpochSecond() - window.startedAt.getEpochSecond()
                        >= WINDOW_SECONDS) {

            clients.put(clientId, new RequestWindow(now, 1));
            return true;
        }

        if (window.requestCount >= MAX_REQUESTS) {
            return false;
        }

        window.requestCount++;
        return true;
    }

    private static class RequestWindow {
        private final Instant startedAt;
        private int requestCount;

        private RequestWindow(Instant startedAt, int requestCount) {
            this.startedAt = startedAt;
            this.requestCount = requestCount;
        }
    }
}
