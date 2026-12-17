package com.birdvision.auth;

import com.birdvision.common.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoginAttemptLimiterTest {

    @Test
    void successClearsFailuresAndWindowExpires() {
        AdjustableClock clock = new AdjustableClock(Instant.parse("2026-11-25T10:00:00Z"));
        LoginAttemptLimiter limiter = new LoginAttemptLimiter(2, 15, clock);

        limiter.recordFailure("alice");
        limiter.recordFailure("alice");
        assertThatThrownBy(() -> limiter.checkAllowed("alice")).isInstanceOf(BusinessException.class);

        limiter.recordSuccess("alice");
        assertThatCode(() -> limiter.checkAllowed("alice")).doesNotThrowAnyException();

        limiter.recordFailure("alice");
        limiter.recordFailure("alice");
        clock.plus(Duration.ofMinutes(16));
        assertThatCode(() -> limiter.checkAllowed("alice")).doesNotThrowAnyException();
    }

    private static final class AdjustableClock extends Clock {
        private Instant instant;

        private AdjustableClock(Instant instant) {
            this.instant = instant;
        }

        private void plus(Duration duration) {
            instant = instant.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
