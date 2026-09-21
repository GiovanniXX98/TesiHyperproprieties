package it.univr.tesi.domain2.transitivita;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: ArrayInt (Versione BUGGY)
 * Origine: ArrayInt-false.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): SODDISFATTA (0 == -0)
 * - 3-Safety (Transitività di > 0): SODDISFATTA
 * - 3-Safety (Transitività di equivalenza): VIOLATA!
 *
 * BUG: Confronta gli array solo fino alla lunghezza minima. Se un array è prefisso
 * dell'altro, il loop termina e restituisce 0 senza verificare se uno dei due è più lungo!
 * Esempio di violazione (3-Safety):
 * x = [1, 2, 4], y = [1, 2], z = [1, 2, 3]
 * compare(x, y) == 0  (x e y sono considerati "uguali")
 * compare(y, z) == 0  (y e z sono considerati "uguali")
 * Ma compare(x, z) == 1  (4 > 3, quindi x > z)!
 * La transitività dell'equivalenza (x == y && y == z => x == z) è infranta.
 */
public class ArrayIntBuggy implements Comparable<ArrayIntBuggy>, Comparator<ArrayIntBuggy> {

    private final int[] elements;

    public ArrayIntBuggy(int... elements) {
        this.elements = (elements == null) ? new int[0] : elements.clone();
    }

    public int length() {
        return elements.length;
    }

    public int get(int pos) {
        return elements[pos];
    }

    @Override
    public int compare(ArrayIntBuggy o1, ArrayIntBuggy o2) {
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

        // BUG: manca il controllo su o1.length() vs o2.length()!
        return 0;
    }

    @Override
    public int compareTo(ArrayIntBuggy other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "ArrayIntBuggy" + Arrays.toString(elements);
    }
}
