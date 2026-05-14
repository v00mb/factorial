package org.example;

import java.util.concurrent.BlockingQueue;

public class Worker implements Runnable {
    private final BlockingQueue<Task> taskQueue;
    private final ResultStore store;
    private final FactorialCalculator calculator;
    private final RateLimiter rateLimiter;

    public Worker(BlockingQueue<Task> taskQueue,
                  ResultStore store,
                  FactorialCalculator calculator,
                  RateLimiter rateLimiter) {
        this.taskQueue = taskQueue;
        this.store = store;
        this.calculator = calculator;
        this.rateLimiter = rateLimiter;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Task task = taskQueue.take();
                if (task.isPoisonPill()) {
                    break;
                }
                rateLimiter.acquire();
                try {
                    var fact = calculator.calculate(task.value);
                    store.putResult(task.index, new Result(task.value, fact));
                } catch (RuntimeException ex) {
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}