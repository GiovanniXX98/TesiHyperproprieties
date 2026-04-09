package it.univr.tesi.domain;
public class Task {
    public final int id;
    public final boolean isEmergency;
    public Task(int id, boolean emer) { this.id = id; this.isEmergency = emer; }
    @Override public String toString() { return "Task(" + id + (isEmergency ? ", EMER" : "") + ")"; }
}
