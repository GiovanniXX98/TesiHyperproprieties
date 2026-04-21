package it.univr.tesi.domain;

public enum TaskPriority {
    LOW(1), MEDIUM(2), HIGH(3), EMERGENCY(4);

    public final int level;

    TaskPriority(int level) {
        this.level = level;
    }

    public boolean isHigherThan(TaskPriority other) {
        return this.level > other.level;
    }

    public boolean isHigherOrEqual(TaskPriority other) {
        return this.level >= other.level;
    }
}