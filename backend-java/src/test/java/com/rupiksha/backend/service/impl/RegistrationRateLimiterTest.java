package com.rupiksha.backend.service.impl;

import com.rupiksha.backend.service.RateLimitExceededException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegistrationRateLimiterTest {

    private RegistrationRateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        rateLimiter = new RegistrationRateLimiter();
    }

    @Test
    @DisplayName("IP rate limit allows up to 5 attempts then blocks 6th")
    void ipRateLimit_exceeded_throwsException() {
        for (int i = 0; i < 5; i++) {
            assertThatCode(() -> rateLimiter.checkAndIncrement("192.168.1.100", null))
                    .doesNotThrowAnyException();
        }

        assertThatThrownBy(() -> rateLimiter.checkAndIncrement("192.168.1.100", null))
                .isInstanceOf(RateLimitExceededException.class)
                .hasMessageContaining("Too many registration attempts from this IP address");
    }

    @Test
    @DisplayName("Mobile rate limit allows up to 3 attempts then blocks 4th")
    void mobileRateLimit_exceeded_throwsException() {
        for (int i = 0; i < 3; i++) {
            assertThatCode(() -> rateLimiter.checkAndIncrement(null, "9876543210"))
                    .doesNotThrowAnyException();
        }

        assertThatThrownBy(() -> rateLimiter.checkAndIncrement(null, "9876543210"))
                .isInstanceOf(RateLimitExceededException.class)
                .hasMessageContaining("Too many registration attempts for this mobile number");
    }
}
