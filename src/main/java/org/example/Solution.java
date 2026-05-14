package org.example;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Solution {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter pool size N: ");
        int poolSize = Math.max(1, scanner.nextInt());
        scanner.close();
        Path input = Paths.get("input.txt");
        Path output = Paths.get("output.txt");
        if (!Files.exists(input) || !Files.isRegularFile(input) || !Files.isReadable(input)) {
            System.err.println("Input file `input.txt` does not exist or is not readable. Create the file and try again.");
            return;
        }
        Path parent = output.toAbsolutePath().getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        BlockingQueue<Task> taskQueue = new LinkedBlockingQueue<>();
        ResultStore store = new ResultStore();
        RateLimiter rateLimiter = new RateLimiter(100);
        FactorialCalculator calculator = new FactorialCalculator();
        Thread reader = new Thread(new Reader(input, taskQueue, poolSize, store), "Reader");
        Thread writer = new Thread(new Writer(output, store), "Writer");
        ExecutorService workers = Executors.newFixedThreadPool(poolSize);
        for (int i = 0; i < poolSize; i++) {
            workers.submit(new Worker(taskQueue, store, calculator, rateLimiter));
        }
        reader.start();
        writer.start();
        reader.join();
        workers.shutdown();
        workers.awaitTermination(Long.MAX_VALUE, TimeUnit.SECONDS);
        writer.join();
        rateLimiter.shutdown();
        System.out.println("All done. Results written to output.txt");
    }
}