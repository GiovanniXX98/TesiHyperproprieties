package it.univr.tesi.domain2.antisimmetria;

import java.util.Comparator;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: Word (Versione BUGGY)
 * Origine: Word-false.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): VIOLATA!
 * - 3-Safety (Transitività): VIOLATA!
 *
 * BUG: Quando count è uguale:
 * if (o1.length > o2.length) ... return -1;
 * else ... return 1;
 * Se due parole hanno la stessa identica lunghezza e gli stessi caratteri,
 * il codice entra nel ramo 'else', scorre tutti i caratteri identici e alla fine
 * ritorna 1!
 * Pertanto compare(w, w) == 1 per qualsiasi parola a parità di count,
 * e compare(w1, w2) == 1 e compare(w2, w1) == 1 per parole identiche.
 */
public class WordBuggy implements Comparable<WordBuggy>, Comparator<WordBuggy> {

    public final String text;
    public final int count;

    public WordBuggy(String text, int count) {
        this.text = (text == null) ? "" : text;
        this.count = count;
    }

    @Override
    public int compare(WordBuggy o1, WordBuggy o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        int left = o1.count;
        int right = o2.count;

        if (left == right) {
            int len1 = o1.text.length();
            int len2 = o2.text.length();

            if (len1 > len2) {
                int i1 = 0;
                while (i1 < len1) {
                    if (i1 < len2 && Integer.compare(o1.text.charAt(i1), o2.text.charAt(i1)) < 0)
                        return 1;
                    i1++;
                }
                return -1;
            } else {
                int i2 = 0;
                while (i2 < len2) {
                    if (i2 < len1 && Integer.compare(o1.text.charAt(i2), o2.text.charAt(i2)) < 0)
                        return -1;
                    i2++;
                }
                return 1; // BUG: ritorna 1 anche per parole identiche (len1 == len2 e stessi caratteri)!
            }
        } else {
            return (left > right) ? 1 : -1;
        }
    }

    @Override
    public int compareTo(WordBuggy other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "WordBuggy('" + text + "', count=" + count + ")";
    }
}
