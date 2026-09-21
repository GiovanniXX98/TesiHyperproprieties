package it.univr.tesi.domain2.transitivita;

import java.util.Comparator;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: Node (Versione CORRETTA)
 * Origine: Node-true.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): [SODDISFATTA]
 * - 3-Safety (Transitività): [SODDISFATTA]
 * - 3-Safety (Transitività equivalenza): [SODDISFATTA]
 */
public class Node implements Comparable<Node>, Comparator<Node> {

    public final int id;
    public final boolean hasKey;
    public final int order;

    public Node(int id, boolean hasKey, int order) {
        this.id = id;
        this.hasKey = hasKey;
        this.order = order;
    }

    @Override
    public int compare(Node o1, Node o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        if (o1.hasKey && o2.hasKey) {
            if (o1.order < o2.order) return -1;
            else if (o1.order > o2.order) return 1;
            else return 0;
        }

        // Correzione: criterio di tie-breaker deterministico su id
        return Integer.compare(o1.id, o2.id);
    }

    @Override
    public int compareTo(Node other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "Node(id=" + id + ", hasKey=" + hasKey + ", order=" + order + ")";
    }
}
