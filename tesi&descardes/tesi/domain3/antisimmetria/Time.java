package it.univr.tesi.domain3.antisimmetria;
public class Time {
    public int ora;
    public int volumeTotale;
    public int compare(Time o1, Time o2) {
        if (o1.ora == o2.ora) {
            if (o1.volumeTotale > o2.volumeTotale) return 1;
            else {
                if (o1.volumeTotale < o2.volumeTotale) return -1;
                else return 0;
            }
        } else {
            if (o1.ora > o2.ora) return 1;
            else return -1;
        }
    }
}
