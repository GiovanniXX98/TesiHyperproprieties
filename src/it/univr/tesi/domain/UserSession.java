package it.univr.tesi.domain;
public class UserSession {
    public final String userId;
    public final long startTime;
    public UserSession(String id, long time) { this.userId = id; this.startTime = time; }
    @Override public String toString() { return "Session(" + userId + ")"; }
}
