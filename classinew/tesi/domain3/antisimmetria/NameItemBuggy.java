package it.univr.tesi.domain3.antisimmetria;
public class NameItemBuggy {
    public int name;
    public int compare(NameItemBuggy o1, NameItemBuggy o2) {
        if (o1.name == 1) return 1;
        if (o2.name == 1) return -1;
        if (o1.name < o2.name) return -1;
        if (o1.name > o2.name) return 1;
        return 0;
    }
}
