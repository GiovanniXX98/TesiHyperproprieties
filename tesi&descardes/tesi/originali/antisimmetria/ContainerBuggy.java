package it.univr.tesi.domain2.antisimmetria;

import java.util.Comparator;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: Container (Versione BUGGY)
 * Origine: Container-false-v1.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): VIOLATA!
 * - 3-Safety (Transitività): VIOLATA!
 * - 3-Safety (Transitività equivalenza): VIOLATA!
 *
 * BUG: Se o1.departureTime < o2.departureTime ritorna -1; se tutti i campi sono identici ritorna 0;
 * in QUALSIASI altro caso ritorna 1!
 * Quindi se o1.departureTime == o2.departureTime ma differiscono per maxDuration:
 * compare(o1, o2) cade nell'else e ritorna 1.
 * compare(o2, o1) cade nell'else e ritorna anch'esso 1!
 * Entrambi affermano di essere strettamente maggiori dell'altro: sgn(1) != -sgn(1).
 */
public class ContainerBuggy implements Comparable<ContainerBuggy>, Comparator<ContainerBuggy> {

    public final int departureTime;
    public final int departureMaxDuration;
    public final int departureTransportCompany;
    public final int departureTransportType;

    public ContainerBuggy(int departureTime, int departureMaxDuration, int departureTransportCompany, int departureTransportType) {
        this.departureTime = departureTime;
        this.departureMaxDuration = departureMaxDuration;
        this.departureTransportCompany = departureTransportCompany;
        this.departureTransportType = departureTransportType;
    }

    @Override
    public int compare(ContainerBuggy o1, ContainerBuggy o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        if (o1.departureTime < o2.departureTime)
            return -1;
        else if ((o1.departureTime == o2.departureTime) &&
                (o1.departureMaxDuration == o2.departureMaxDuration) &&
                (o1.departureTransportCompany == o2.departureTransportCompany) &&
                (o1.departureTransportType == o2.departureTransportType))
            return 0;
        else
            return 1; // BUG: asimmetria se departureTime coincide ma gli altri attributi differiscono
    }

    @Override
    public int compareTo(ContainerBuggy other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "ContainerBuggy(time=" + departureTime + ", dur=" + departureMaxDuration +
               ", comp=" + departureTransportCompany + ", type=" + departureTransportType + ")";
    }
}
