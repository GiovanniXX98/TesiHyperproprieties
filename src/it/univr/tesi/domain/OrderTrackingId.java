package it.univr.tesi.domain;

public class OrderTrackingId {
    public final String id;

    public OrderTrackingId(String id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderTrackingId)) return false;
        return ((OrderTrackingId) o).id.equals(this.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "TrackingId(" + id + ")";
    }
}