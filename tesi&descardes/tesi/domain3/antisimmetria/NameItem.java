package it.univr.tesi.domain3.antisimmetria;

public class NameItem {
    public int name;

    public int compare(NameItem o1, NameItem o2) {
        if (o1.name == o2.name) {
            return 0;
        }

        // Simulazione del loop sulla PRIORITY_LIST = { 1, 2, 3 } "srotolato" (unrolled)
        // per evitare che Descartes vada in crash per la mancanza di supporto agli array.
        if (1 == o1.name) return 1;
        if (1 == o2.name) return -1;
        
        if (2 == o1.name) return 1;
        if (2 == o2.name) return -1;
        
        if (3 == o1.name) return 1;
        if (3 == o2.name) return -1;

        if (o1.name < o2.name) {
            return -1;
        } else {
            return 1;
        }
    }
}
