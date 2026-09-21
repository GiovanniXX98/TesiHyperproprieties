package it.univr.tesi.domain3.antisimmetria;
public class Match {
    public int score;
    public int compare(Match o1, Match o2) {
        if (o1.score < o2.score) return -1;
        if (o1.score > o2.score) return 1;
        return 0;
    }
}
