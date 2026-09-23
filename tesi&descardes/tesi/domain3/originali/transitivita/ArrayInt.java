package it.univr.tesi.domain2.transitivita;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: ArrayInt (Versione CORRETTA)
 * Origine: ArrayInt-true.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): [SODDISFATTA]
 * - 3-Safety (Transitività): [SODDISFATTA]
 * - 3-Safety (Transitività equivalenza): [SODDISFATTA]
 */
public class ArrayInt implements Comparable<ArrayInt>, Comparator<ArrayInt> {

    private final int[] elements;

    public ArrayInt(int... elements) {
        this.elements = (elements == null) ? new int[0] : elements.clone();
    }

    public int length() {
        return elements.length;
    }

    public int get(int pos) {
        return elements[pos];
    }

    @Override
    public int compare(ArrayInt o1, ArrayInt o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        int index = 0;
        int minLen = Math.min(o1.length(), o2.length());

        while (index < minLen) {
            int aentry = o1.get(index);
            int bentry = o2.get(index);
            if (aentry < bentry) {
                return -1;
            }
            if (aentry > bentry) {
                return 1;
            }
            index++;
        }

        // Se il prefisso comune è identico, l'array più corto viene prima
        if (o1.length() < o2.length()) {
            return -1;
        }
        if (o1.length() > o2.length()) {
            return 1;
        }
        return 0;
    }

    @Override
    public int compareTo(ArrayInt other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "ArrayInt" + Arrays.toString(elements);
    }
}
