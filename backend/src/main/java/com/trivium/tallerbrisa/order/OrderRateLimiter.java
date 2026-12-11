package com.trivium.tallerbrisa.order;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.trivium.tallerbrisa.exception.TooManyRequestsException;

@Component
public class OrderRateLimiter {
    private final Clock clock;
    private final int maxOrders;
    private final Duration window;
    private final Map<String, Deque<Instant>> ordersByClient = new ConcurrentHashMap<>();

    public OrderRateLimiter(
            Clock clock,
            @Value("${orders.rate-limit.max-orders:5}") int maxOrders,
            @Value("${orders.rate-limit.window:PT1H}") Duration window) {
        this.clock = clock;
        this.maxOrders = maxOrders;
        this.window = window;
    }

    public void acquire(String clientAddress) {
        Instant now = clock.instant();
        Instant windowStart = now.minus(window);
        ordersByClient.compute(clientAddress, (address, timestamps) -> {
            Deque<Instant> recentOrders = timestamps == null ? new ArrayDeque<>() : timestamps;
            while (!recentOrders.isEmpty() && !recentOrders.peekFirst().isAfter(windowStart)) {
                recentOrders.pollFirst();
            }
            if (recentOrders.size() >= maxOrders) {
                throw new TooManyRequestsException("Has hecho demasiados pedidos de prueba. Inténtalo más tarde.");
            }
            recentOrders.addLast(now);
            return recentOrders;
        });
    }
}
