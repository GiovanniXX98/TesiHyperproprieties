package it.univr.tesi.domain;

public class OrderTrackingId {
    public final String id;
    public final String storeid;

    public OrderTrackingId(String id, String storeid) {
        this.id = id;
        this.storeid = storeid;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderTrackingId)) return false;
        OrderTrackingId other = (OrderTrackingId) o;
        return other.id.equals(this.id) && other.storeid.equals(this.storeid);
    }

    @Override
    public int hashCode() {
        return (storeid + id).hashCode();
    }

    @Override
    public String toString() {
        return "TrackingId(" + storeid + "," + id + ")";
    }
}
