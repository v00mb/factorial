package org.example;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Writer implements Runnable {
    private final Path output;
    private final ResultStore store;

    public Writer(Path output, ResultStore store) {
        this.output = output;
        this.store = store;
    }

    @Override
    public void run() {
        try (BufferedWriter bw = Files.newBufferedWriter(output)) {
            while (true) {
                Result r = store.takeNextOrNull();
                if (r == null) break;
                bw.write(r.value() + " = " + r.factorial().toString());
                bw.newLine();
            }
            bw.flush();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}