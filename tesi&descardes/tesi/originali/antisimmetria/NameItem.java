package it.univr.tesi.domain2.antisimmetria;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: NameComparator (Versione CORRETTA)
 * Origine: NameComparator-true.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): [SODDISFATTA]
 * - 3-Safety (Transitività): [SODDISFATTA]
 * - 3-Safety (Transitività equivalenza): [SODDISFATTA]
 */
public class NameItem implements Comparable<NameItem>, Comparator<NameItem> {

    public final String name;
    private static final List<String> PRIORITY_LIST = Arrays.asList("VIP", "ADMIN", "ROOT");

    public NameItem(String name) {
        this.name = (name == null) ? "" : name;
    }

    @Override
    public int compare(NameItem o1, NameItem o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        String x = o1.name;
        String y = o2.name;

        // Correzione: se gli elementi sono identici, ritorna 0 immediatamente
        if (x.equals(y)) {
            return 0;
        }

        // Verifica se uno dei due è nella lista prioritaria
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
    public int compareTo(NameItem other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "NameItem('" + name + "')";
    }
}
