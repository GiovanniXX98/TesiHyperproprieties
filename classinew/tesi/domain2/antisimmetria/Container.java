package it.univr.tesi.domain2.antisimmetria;

import java.util.Comparator;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: Container (Versione CORRETTA)
 * Origine: Container-true.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): [SODDISFATTA]
 * - 3-Safety (Transitività): [SODDISFATTA]
 * - 3-Safety (Transitività equivalenza): [SODDISFATTA]
 */
public class Container implements Comparable<Container>, Comparator<Container> {

    public final int departureTime;
    public final int departureMaxDuration;
    public final int departureTransportCompany;
    public final int departureTransportType;

    public Container(int departureTime, int departureMaxDuration, int departureTransportCompany, int departureTransportType) {
        this.departureTime = departureTime;
        this.departureMaxDuration = departureMaxDuration;
        this.departureTransportCompany = departureTransportCompany;
        this.departureTransportType = departureTransportType;
    }

    @Override
    public int compare(Container o1, Container o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        int rv = Integer.compare(o1.departureTime, o2.departureTime);
        if (rv == 0) {
            rv = Integer.compare(o1.departureMaxDuration, o2.departureMaxDuration);
            if (rv == 0) {
                rv = Integer.compare(o1.departureTransportCompany, o2.departureTransportCompany);
                if (rv == 0) {
                    rv = Integer.compare(o1.departureTransportType, o2.departureTransportType);
                }
            }
        }
        return rv;
    }

    @Override
    public int compareTo(Container other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "Container(time=" + departureTime + ", dur=" + departureMaxDuration +
               ", comp=" + departureTransportCompany + ", type=" + departureTransportType + ")";
    }
}
