package it.univr.tesi.domain;

public class PriorityTask extends Task {
    public final TaskPriority priority;

    public PriorityTask(int id, TaskPriority p) {
        super(id, p == TaskPriority.EMERGENCY);
        this.priority = p;
    }

    @Override
    public String toString() {
        return "PriorityTask(id=" + id + ", priority=" + priority + ")";
    }
}