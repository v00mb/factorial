package org.example;

import java.util.HashMap;
import java.util.Map;

public class ResultStore {
    private final Map<Integer, Result> results = new HashMap<>();
    private int nextToWrite = 1;
    private int totalCount = -1;
    private boolean readingDone = false;

    public synchronized void putResult(int index, Result result) {
        results.put(index, result);
        notifyAll();
    }

    public synchronized void setTotalCount(int count) {
        this.totalCount = count;
        notifyAll();
    }

    public synchronized void markReadingDone() {
        this.readingDone = true;
        notifyAll();
    }

    public synchronized Result takeNextOrNull() throws InterruptedException {
        while (true) {
            if (results.containsKey(nextToWrite)) {
                return results.remove(nextToWrite++);
            }
            if (readingDone && totalCount >= 0 && nextToWrite > totalCount) {
                return null;
            }
            wait();
        }
    }
}