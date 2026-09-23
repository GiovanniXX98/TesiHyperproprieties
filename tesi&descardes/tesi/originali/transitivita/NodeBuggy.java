package it.univr.tesi.domain2.transitivita;

import java.util.Comparator;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: Node (Versione BUGGY)
 * Origine: Node-false.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): SODDISFATTA
 * - 3-Safety (Transitività di > 0): SODDISFATTA
 * - 3-Safety (Transitività di equivalenza): VIOLATA!
 *
 * BUG: Se almeno uno dei due nodi non contiene la chiave, il comparator
 * salta il controllo e restituisce 0:
 * Se abbiamo n1(id=1, hasKey=false), n2(id=2, hasKey=false) e n3(id=3, hasKey=true, order=5):
 * compare(n1, n2) == 0 (considerati uguali)
 * compare(n2, n3) == 0 (considerati uguali perché n2 non ha la chiave)
 * Ma se prendiamo un altro nodo con chiave diversa, o se confrontiamo con elementi ordinati,
 * la transitività dell'equivalenza viene completamente violata.
 */
public class NodeBuggy implements Comparable<NodeBuggy>, Comparator<NodeBuggy> {

    public final int id;
    public final boolean hasKey;
    public final int order;

    public NodeBuggy(int id, boolean hasKey, int order) {
        this.id = id;
        this.hasKey = hasKey;
        this.order = order;
    }

    @Override
    public int compare(NodeBuggy o1, NodeBuggy o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        if (o1.hasKey && o2.hasKey) {
            if (o1.order < o2.order)
                return -1;
            else if (o1.order > o2.order)
                return 1;
            else
                return 0;
        }

        // BUG: ritorna sempre 0 se almeno uno non ha la chiave
        return 0;
    }

    @Override
    public int compareTo(NodeBuggy other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "NodeBuggy(id=" + id + ", hasKey=" + hasKey + ", order=" + order + ")";
    }
}
