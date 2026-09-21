package it.univr.tesi.domain.determinismo;

import java.util.*;

public class OrderTrackingIdbuggy {
    public final String id;
    public final String storeid;
    public String valore;

    public OrderTrackingIdbuggy(String id, String storeid) {
        this.id = id;
        this.storeid = storeid;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        // BUG: Qui viene usato erroneamente instanceof OrderTrackingId (la classe
        // corretta)
        // oppure ignora lo storeid. In questo caso implementiamo l'ignoranza dello
        // storeid.
        if (!(o instanceof OrderTrackingIdbuggy))
            return false;
        OrderTrackingIdbuggy other = (OrderTrackingIdbuggy) o;
        return other.id.equals(this.id); // Ignora storeid -> Bug di iniettività
    }

    @Override
    public int hashCode() {
        return valore != null ? valore.hashCode() : 0;
    }

    public int creaHash() {
        valore = storeid + id;
        return valore.hashCode();
    }

    @Override
    public String toString() {
        return "TrackingIdBuggy(" + storeid + "," + id + ")";
    }
}
