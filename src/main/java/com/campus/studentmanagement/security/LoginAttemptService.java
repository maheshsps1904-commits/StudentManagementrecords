package com.campus.studentmanagement.security;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Locks an email address for 15 minutes after 5 wrong passwords in a row. */
@Service
public class LoginAttemptService {

    private static final int MAX_FAILURES = 5;
    private static final Duration LOCK_TIME = Duration.ofMinutes(15);

    private record State(int failures, Instant lockedUntil) {}

    private final Map<String, State> attempts = new ConcurrentHashMap<>();

    private static String key(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    public void failed(String email) {
        Instant now = Instant.now();
        attempts.compute(key(email), (k, s) -> {
            if (s == null || (s.lockedUntil() != null && s.lockedUntil().isBefore(now))) {
                s = new State(0, null);
            }
            int failures = s.failures() + 1;
            return new State(failures, failures >= MAX_FAILURES ? now.plus(LOCK_TIME) : null);
        });
    }

    public void succeeded(String email) {
        attempts.remove(key(email));
    }

    public boolean isBlocked(String email) {
        State s = attempts.get(key(email));
        return s != null && s.lockedUntil() != null && s.lockedUntil().isAfter(Instant.now());
    }
}
