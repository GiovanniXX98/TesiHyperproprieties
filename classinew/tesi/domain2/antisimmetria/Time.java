package it.univr.tesi.domain2.antisimmetria;

import java.util.Comparator;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: Time (Versione CORRETTA)
 * Origine: Time-true.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): sgn(compare(o1, o2)) == -sgn(compare(o2, o1)) [SODDISFATTA]
 * - 3-Safety (Transitività): [SODDISFATTA]
 * - 3-Safety (Transitività equivalenza): [SODDISFATTA]
 */
public class Time implements Comparable<Time>, Comparator<Time> {

    public final int ora;
    public final int volumeTotale;

    public Time(int ora, int volumeTotale) {
        this.ora = ora;
        this.volumeTotale = volumeTotale;
    }

    @Override
    public int compare(Time o1, Time o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        int cmp = Integer.compare(o1.ora, o2.ora);
        if (cmp == 0) {
            cmp = Integer.compare(o1.volumeTotale, o2.volumeTotale);
        }
        return cmp;
    }

    @Override
    public int compareTo(Time other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "Time(ora=" + ora + ", vol=" + volumeTotale + ")";
    }
}
