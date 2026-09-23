package it.univr.tesi.domain2.antisimmetria;

import java.util.Comparator;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: Word (Versione CORRETTA)
 * Origine: Word-true.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): [SODDISFATTA]
 * - 3-Safety (Transitività): [SODDISFATTA]
 * - 3-Safety (Transitività equivalenza): [SODDISFATTA]
 */
public class Word implements Comparable<Word>, Comparator<Word> {

    public final String text;
    public final int count;

    public Word(String text, int count) {
        this.text = (text == null) ? "" : text;
        this.count = count;
    }

    @Override
    public int compare(Word o1, Word o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        int left = o1.count;
        int right = o2.count;

        if (left == right) {
            int i = 0;
            int len1 = o1.text.length();
            int len2 = o2.text.length();
            int minLen = Math.min(len1, len2);

            while (i < minLen) {
                int diff = o1.text.charAt(i) - o2.text.charAt(i);
                if (diff < 0) return -1;
                if (diff > 0) return 1;
                i++;
            }

            return len1 - len2;
        } else {
            return (left > right) ? 1 : -1;
        }
    }

    @Override
    public int compareTo(Word other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "Word('" + text + "', count=" + count + ")";
    }
}
