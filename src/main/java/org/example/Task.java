package org.example;

public final class Task {
    public static final Task POISON_PILL = new Task(-1, 0);

    public final int index;
    public final int value;

    public Task(int index, int value) {
        this.index = index;
        this.value = value;
    }

    public boolean isPoisonPill() {
        return this == POISON_PILL || index < 0;
    }
}
