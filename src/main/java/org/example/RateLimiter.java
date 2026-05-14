package org.example;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class RateLimiter {
    private final Semaphore permits;
    private final ScheduledExecutorService scheduler;

    public RateLimiter(int maxPerSecond) {
        this.permits = new Semaphore(maxPerSecond);
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            int available = permits.availablePermits();
            if (available < maxPerSecond) {
                permits.release(maxPerSecond - available);
            }
        }, 1, 1, TimeUnit.SECONDS);
    }

    public void acquire() throws InterruptedException {
        permits.acquire();
    }

    public void shutdown() {
        scheduler.shutdownNow();
    }
}