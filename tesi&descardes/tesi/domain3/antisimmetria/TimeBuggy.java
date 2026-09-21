package it.univr.tesi.domain3.antisimmetria;
public class TimeBuggy {
    public int ora;
    public int volumeTotale;
    public int compare(TimeBuggy o1, TimeBuggy o2) {
        if (o1.ora == o2.ora) {
            if (o1.volumeTotale > o2.volumeTotale) return 1;
            else return -1;
        } else {
            if (o1.ora > o2.ora) return 1;
            else return -1;
        }
    }
}
