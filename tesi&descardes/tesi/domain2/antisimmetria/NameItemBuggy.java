package it.univr.tesi.domain2.antisimmetria;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: NameComparator (Versione BUGGY)
 * Origine: NameComparator-false.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): VIOLATA!
 *
 * BUG: Manca il controllo if (x.equals(y)) return 0 all'inizio!
 * Se due oggetti hanno lo stesso nome prioritario (es. "VIP"):
 * Il loop controlla se current.equals(x): vero -> return 1!
 * Quindi compare(o, o) restituisce 1 invece di 0!
 * Inoltre, per o1("VIP") e o2("VIP"), sia compare(o1, o2) che compare(o2, o1)
 * restituiscono 1, violando l'antisimmetria: sgn(1) != -sgn(1).
 */
public class NameItemBuggy implements Comparable<NameItemBuggy>, Comparator<NameItemBuggy> {

    public final String name;
    private static final List<String> PRIORITY_LIST = Arrays.asList("VIP", "ADMIN", "ROOT");

    public NameItemBuggy(String name) {
        this.name = (name == null) ? "" : name;
    }

    @Override
    public int compare(NameItemBuggy o1, NameItemBuggy o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        String x = o1.name;
        String y = o2.name;

        // BUG: Manca il controllo if (x.equals(y)) return 0;

        for (String current : PRIORITY_LIST) {
            if (current.equals(x)) {
                return 1;
            }
            if (current.equals(y)) {
                return -1;
            }
        }

        return x.compareTo(y);
    }

    @Override
    public int compareTo(NameItemBuggy other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "NameItemBuggy('" + name + "')";
    }
}
