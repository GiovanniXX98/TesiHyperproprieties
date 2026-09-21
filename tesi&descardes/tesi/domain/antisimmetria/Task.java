package it.univr.tesi.domain.antisimmetria;

import java.util.*;

public class Task implements Comparable<Task> {
    public final int id;
    public final boolean isEmergency;

    public Task(int id, boolean emer) {
        this.id = id;
        this.isEmergency = emer;
    }

    @Override
    public int compareTo(Task t) {
        if (t == null)
            return -1;
        else if (t.isEmergency && !this.isEmergency)
            return 1;
        else if (this.isEmergency && !t.isEmergency)
            return -1;
        else if (this.isEmergency && t.isEmergency)
            return Integer.compare(this.id, t.id);
        else
            return Integer.compare(this.id, t.id);
    }

    @Override
    public String toString() {
        return "Task(" + id + (isEmergency ? ", EMER" : "") + ")";
    }
}
