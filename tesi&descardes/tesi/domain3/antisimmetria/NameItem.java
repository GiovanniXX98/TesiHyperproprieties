package it.univr.tesi.domain3.antisimmetria;
public class NameItem {
    public int name;
    public int compare(NameItem o1, NameItem o2) {
        if (o1.name == o2.name) return 0;
        if (o1.name == 1) return 1;
        if (o2.name == 1) return -1;
        if (o1.name < o2.name) return -1;
        else return 1;
    }
}
