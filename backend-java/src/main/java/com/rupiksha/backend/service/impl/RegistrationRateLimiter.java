package com.rupiksha.backend.service.impl;

import com.rupiksha.backend.service.RateLimitExceededException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class RegistrationRateLimiter {
    public static final int IP_MAX_ATTEMPTS = 5;
    public static final Duration IP_WINDOW = Duration.ofMinutes(15);

    public static final int MOBILE_MAX_ATTEMPTS = 3;
    public static final Duration MOBILE_WINDOW = Duration.ofHours(1);

    private static class LocalTracker {
        private final Deque<Instant> timestamps = new ArrayDeque<>();

        synchronized boolean tryAcquire(int maxLimit, Duration window) {
            Instant cutoff = Instant.now().minus(window);
            while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(cutoff)) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= maxLimit) {
                return false;
            }
            timestamps.addLast(Instant.now());
            return true;
        }
    }

    private final Map<String, LocalTracker> localIpTrackers = new ConcurrentHashMap<>();
    private final Map<String, LocalTracker> localMobileTrackers = new ConcurrentHashMap<>();

    public void checkAndIncrement(String clientIp, String mobile) {
        if (clientIp != null && !clientIp.isBlank() && !"unknown".equalsIgnoreCase(clientIp.trim())) {
            enforceIpLimit(clientIp.trim());
        }

        if (mobile != null && !mobile.isBlank()) {
            String clean = cleanMobile(mobile);
            if (!clean.isBlank()) {
                enforceMobileLimit(clean);
            }
        }
    }

    private void enforceIpLimit(String ip) {
        LocalTracker tracker = localIpTrackers.computeIfAbsent(ip, k -> new LocalTracker());
        if (!tracker.tryAcquire(IP_MAX_ATTEMPTS, IP_WINDOW)) {
            log.warn("Registration IP rate limit exceeded: ip={}", ip);
            throw new RateLimitExceededException("Too many registration attempts from this IP address. Please try again after 15 minutes.");
        }
    }

    private void enforceMobileLimit(String mobile) {
        LocalTracker tracker = localMobileTrackers.computeIfAbsent(mobile, k -> new LocalTracker());
        if (!tracker.tryAcquire(MOBILE_MAX_ATTEMPTS, MOBILE_WINDOW)) {
            log.warn("Registration mobile rate limit exceeded: mobile={}", mobile);
            throw new RateLimitExceededException("Too many registration attempts for this mobile number. Please try again after 1 hour.");
        }
    }

    private String cleanMobile(String mobile) {
        if (mobile == null) return "";
        String digits = mobile.replaceAll("[^0-9]", "");
        if (digits.length() > 10 && digits.startsWith("91")) {
            digits = digits.substring(digits.length() - 10);
        }
        return digits;
    }
}
