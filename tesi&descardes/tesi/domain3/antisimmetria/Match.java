package it.univr.tesi.domain3.antisimmetria;

public class Match {
    public int score;
    public int seq1start;
    public int seq2start;

    public int compare(Match o1, Match o2) {
        if (o1.score > o2.score) return -1;
        if (o1.score < o2.score) return 1;
        if (o1.seq1start < o2.seq1start) return -1;
        if (o1.seq1start > o2.seq1start) return 1;
        return 0;
    }
}
