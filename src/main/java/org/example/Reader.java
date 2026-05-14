package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.BlockingQueue;

public class Reader implements Runnable {
    private final Path input;
    private final BlockingQueue<Task> taskQueue;
    private final int workerCount;
    private final ResultStore store;

    public Reader(Path input, BlockingQueue<Task> taskQueue, int workerCount, ResultStore store) {
        this.input = input;
        this.taskQueue = taskQueue;
        this.workerCount = workerCount;
        this.store = store;
    }

    @Override
    public void run() {
        int idx = 1;
        int validCount = 0;
        try (BufferedReader br = Files.newBufferedReader(input)) {
            String line;
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;
                final int value;
                try {
                    value = Integer.parseInt(trimmed);
                } catch (NumberFormatException ex) {
                    continue;
                }
                Task t = new Task(idx++, value);
                taskQueue.put(t);
                validCount++;
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            store.setTotalCount(validCount);
            store.markReadingDone();
            for (int i = 0; i < workerCount; i++) {
                try {
                    taskQueue.put(Task.POISON_PILL);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
}
