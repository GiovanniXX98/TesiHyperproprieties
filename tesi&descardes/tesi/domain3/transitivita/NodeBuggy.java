package it.univr.tesi.domain3.transitivita;

public class NodeBuggy {
    public int id;
    public int hasKey; // 1 = true, 0 = false
    public int order;

    public int compare(NodeBuggy o1, NodeBuggy o2) {
        // Se entrambi hanno la chiave, ordina per order
        if (o1.hasKey == 1) {
            if (o2.hasKey == 1) {
                if (o1.order < o2.order) return -1;
                if (o1.order > o2.order) return 1;
                return 0;
            }
        }
        
        // BUG: ritorna sempre 0 se almeno uno non ha la chiave,
        // distruggendo la transitività per oggetti con chiavi diverse
        return 0;
    }
}
