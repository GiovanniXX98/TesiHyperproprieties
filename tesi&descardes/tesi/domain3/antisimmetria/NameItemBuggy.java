package it.univr.tesi.domain3.antisimmetria;

public class NameItemBuggy {
    public int name;

    public int compare(NameItemBuggy o1, NameItemBuggy o2) {
        // Simulazione del loop sulla PRIORITY_LIST = { 1, 2, 3 } "srotolato" (unrolled)
        if (1 == o1.name) return 1;
        if (1 == o2.name) return -1;
        
        if (2 == o1.name) return 1;
        if (2 == o2.name) return -1;
        
        if (3 == o1.name) return 1;
        if (3 == o2.name) return -1;

        if (o1.name < o2.name) return -1;
        if (o1.name > o2.name) return 1;
        return 0;
    }
}
