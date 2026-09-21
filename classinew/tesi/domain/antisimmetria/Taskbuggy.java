package it.univr.tesi.domain.antisimmetria;

import java.util.*;

public class Taskbuggy implements Comparable<Taskbuggy> {
    public final int id;
    public final boolean isEmergency;

    public Taskbuggy(int id, boolean emer) {
        this.id = id;
        this.isEmergency = emer;
    }

    @Override
    public int compareTo(Taskbuggy t) {
        if (t == null)
            return -1;
        // BUG: Entrambi dicono di venire prima dell'altro se c'è un'emergenza
        // Violazione di antisimmetria (t1 < t2 && t2 < t1)
        if (this.isEmergency || t.isEmergency)
            return Integer.compare(this.id, t.id);
        return Integer.compare(this.id, t.id);
    }

    @Override
    public String toString() {
        return "TaskBuggy(" + id + (isEmergency ? ", EMER" : "") + ")";
    }
}
