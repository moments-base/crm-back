package com.crm.back.core.contact.service;

import com.crm.back.config.exception.RateLimitExceededException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class ContactRateLimiter {

    private static final int MAX_REQUESTS = 5;
    private static final Duration WINDOW = Duration.ofMinutes(10);

    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    public void check(String clientAddress) {
        Instant now = Instant.now();
        if (windows.size() >= 10_000) {
            windows.entrySet().removeIf(entry -> now.isAfter(entry.getValue().startedAt().plus(WINDOW)));
        }
        Window window = windows.compute(clientAddress, (key, existing) -> {
            if (existing == null || now.isAfter(existing.startedAt().plus(WINDOW))) {
                return new Window(now);
            }
            return existing;
        });
        if (window.requests().incrementAndGet() > MAX_REQUESTS) {
            throw new RateLimitExceededException("문의 요청이 너무 많습니다. 잠시 후 다시 시도해 주세요.");
        }
    }

    private record Window(Instant startedAt, AtomicInteger requests) {
        private Window(Instant startedAt) {
            this(startedAt, new AtomicInteger());
        }
    }
}
