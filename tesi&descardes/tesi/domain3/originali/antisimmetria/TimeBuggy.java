package it.univr.tesi.domain2.antisimmetria;

import java.util.Comparator;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: Time (Versione BUGGY)
 * Origine: Time-false.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): VIOLATA!
 *
 * BUG: Quando `ora` è uguale per entrambi gli oggetti, confronta `volumeTotale`.
 * Se `voltot1 > voltot2` ritorna 1, altrimenti ritorna -1.
 * Non restituisce MAI 0 quando voltot1 == voltot2!
 * Di conseguenza, per due oggetti con ora e volume uguali:
 * compare(o1, o2) == -1 e compare(o2, o1) == -1, violando gravemente l'antisimmetria.
 */
public class TimeBuggy implements Comparable<TimeBuggy>, Comparator<TimeBuggy> {

    public final int ora;
    public final int volumeTotale;

    public TimeBuggy(int ora, int volumeTotale) {
        this.ora = ora;
        this.volumeTotale = volumeTotale;
    }

    @Override
    public int compare(TimeBuggy o1, TimeBuggy o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        int time1 = o1.ora;
        int time2 = o2.ora;

        if (Integer.compare(time1, time2) == 0) {
            int voltot1 = o1.volumeTotale;
            int voltot2 = o2.volumeTotale;

            // BUG: manca il caso di parità (== 0)!
            if (Integer.compare(voltot1, voltot2) > 0) {
                return 1;
            } else {
                return -1; // Ritorna -1 anche se voltot1 == voltot2!
            }
        } else {
            return Integer.compare(time1, time2);
        }
    }

    @Override
    public int compareTo(TimeBuggy other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "TimeBuggy(ora=" + ora + ", vol=" + volumeTotale + ")";
    }
}
