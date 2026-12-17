package com.birdvision.auth;

import com.birdvision.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginAttemptLimiter {

    private final int maxFailures;
    private final Duration window;
    private final Clock clock;
    private final ConcurrentHashMap<String, Attempt> attempts = new ConcurrentHashMap<>();

    public LoginAttemptLimiter(
            @Value("${app.auth.max-login-failures:5}") int maxFailures,
            @Value("${app.auth.login-failure-window-minutes:15}") long windowMinutes,
            Clock clock) {
        if (maxFailures < 1) {
            throw new IllegalArgumentException("登录失败次数上限至少为 1");
        }
        if (windowMinutes < 1) {
            throw new IllegalArgumentException("登录失败统计窗口至少为 1 分钟");
        }
        this.maxFailures = maxFailures;
        this.window = Duration.ofMinutes(windowMinutes);
        this.clock = clock;
    }

    public void checkAllowed(String username) {
        String key = key(username);
        Attempt attempt = attempts.get(key);
        if (attempt == null) {
            return;
        }
        synchronized (attempt) {
            if (attempt.expired(clock.instant(), window)) {
                attempts.remove(key, attempt);
                return;
            }
            if (attempt.failures >= maxFailures) {
                throw BusinessException.tooManyRequests("登录失败次数过多，请稍后再试");
            }
        }
    }

    public void recordFailure(String username) {
        String key = key(username);
        Attempt attempt = attempts.computeIfAbsent(key, ignored -> new Attempt());
        synchronized (attempt) {
            Instant now = clock.instant();
            if (attempt.expired(now, window)) {
                attempt.firstFailure = now;
                attempt.failures = 1;
                return;
            }
            if (attempt.firstFailure == null) {
                attempt.firstFailure = now;
            }
            attempt.failures++;
        }
    }

    public void recordSuccess(String username) {
        attempts.remove(key(username));
    }

    private String key(String username) {
        return username == null ? "" : username.trim();
    }

    private static final class Attempt {
        private int failures;
        private Instant firstFailure;

        private boolean expired(Instant now, Duration window) {
            return firstFailure == null || now.isAfter(firstFailure.plus(window));
        }
    }
}
