package com.trivium.tallerbrisa.order;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.trivium.tallerbrisa.exception.TooManyRequestsException;

class OrderRateLimiterTest {
    private static final String CLIENT = "203.0.113.7";

    private MutableClock clock;
    private OrderRateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-12-07T10:00:00Z"));
        rateLimiter = new OrderRateLimiter(clock, 2, Duration.ofHours(1));
    }

    @Test
    void allowsOrdersUpToTheLimit() {
        assertThatCode(() -> {
            rateLimiter.acquire(CLIENT);
            rateLimiter.acquire(CLIENT);
        }).doesNotThrowAnyException();
    }

    @Test
    void rejectsOrdersOverTheLimit() {
        rateLimiter.acquire(CLIENT);
        rateLimiter.acquire(CLIENT);

        assertThatThrownBy(() -> rateLimiter.acquire(CLIENT)).isInstanceOf(TooManyRequestsException.class);
    }

    @Test
    void allowsOrdersAgainAfterTheWindow() {
        rateLimiter.acquire(CLIENT);
        rateLimiter.acquire(CLIENT);
        clock.advance(Duration.ofMinutes(61));

        assertThatCode(() -> rateLimiter.acquire(CLIENT)).doesNotThrowAnyException();
    }

    @Test
    void limitsEachClientSeparately() {
        rateLimiter.acquire(CLIENT);
        rateLimiter.acquire(CLIENT);

        assertThatCode(() -> rateLimiter.acquire("198.51.100.4")).doesNotThrowAnyException();
    }

    private static final class MutableClock extends Clock {
        private Instant now;

        private MutableClock(Instant now) {
            this.now = now;
        }

        private void advance(Duration duration) {
            now = now.plus(duration);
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
            return now;
        }
    }
}
