package it.univr.tesi.domain3.transitivita;

public class Node {
    public int id;
    public int hasKey; // 1 = true, 0 = false
    public int order;

    public int compare(Node o1, Node o2) {
        // Se entrambi hanno la chiave, ordina per order
        if (o1.hasKey == 1) {
            if (o2.hasKey == 1) {
                if (o1.order < o2.order) return -1;
                if (o1.order > o2.order) return 1;
                return 0;
            }
        }
        
        // Altrimenti (uno o entrambi non hanno la chiave), tie-breaker deterministico su id
        if (o1.id < o2.id) return -1;
        if (o1.id > o2.id) return 1;
        return 0;
    }
}
