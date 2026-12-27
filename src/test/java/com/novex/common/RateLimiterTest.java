package com.novex.common;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class RateLimiterTest {

    private final RateLimiter limiter = new RateLimiter();

    @Test
    void isNotBlockedBeforeAnyHit() {
        assertThat(limiter.isBlocked("k", 3)).isFalse();
    }

    @Test
    void blocksOnceTheLimitIsReached() {
        for (int i = 0; i < 3; i++) {
            assertThat(limiter.isBlocked("k", 3)).isFalse();
            limiter.hit("k", Duration.ofMinutes(5));
        }
        assertThat(limiter.isBlocked("k", 3)).isTrue();
    }

    @Test
    void clearRemovesTheBlock() {
        for (int i = 0; i < 3; i++) limiter.hit("k", Duration.ofMinutes(5));
        limiter.clear("k");
        assertThat(limiter.isBlocked("k", 3)).isFalse();
    }

    @Test
    void keysAreCountedIndependently() {
        for (int i = 0; i < 3; i++) limiter.hit("a", Duration.ofMinutes(5));
        assertThat(limiter.isBlocked("a", 3)).isTrue();
        assertThat(limiter.isBlocked("b", 3)).isFalse();
    }

    @Test
    void theBlockEndsWhenTheWindowExpires() throws InterruptedException {
        for (int i = 0; i < 3; i++) limiter.hit("k", Duration.ofMillis(10));
        Thread.sleep(60);
        assertThat(limiter.isBlocked("k", 3)).isFalse();
    }
}