package it.univr.tesi.domain2.antisimmetria;

import java.util.Comparator;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: Match (Versione CORRETTA)
 * Origine: Match-true.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): sgn(compare(o1, o2)) == -sgn(compare(o2, o1)) [SODDISFATTA]
 * - 3-Safety (Transitività): se o1 > o2 e o2 > o3 => o1 > o3 [SODDISFATTA]
 * - 3-Safety (Transitività equivalenza): se o1 == o2 => sgn(compare(o1, o3)) == sgn(compare(o2, o3)) [SODDISFATTA]
 */
public class Match implements Comparable<Match>, Comparator<Match> {

    public final int score;
    public final int seq1start;
    public final int seq2start;

    public Match(int score, int seq1start, int seq2start) {
        this.score = score;
        this.seq1start = seq1start;
        this.seq2start = seq2start;
    }

    @Override
    public int compare(Match o1, Match o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        // Prima confronta i punteggi (punteggio più alto viene prima)
        if (o1.score > o2.score) return -1;
        if (o1.score < o2.score) return 1;

        // A parità di punteggio, confronta la somma delle posizioni di inizio sequenza
        int pos1 = o1.seq1start + o1.seq2start;
        int pos2 = o2.seq1start + o2.seq2start;
        if (pos1 < pos2) return -1;
        if (pos1 > pos2) return 1;

        return 0;
    }

    @Override
    public int compareTo(Match other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "Match(score=" + score + ", seq1=" + seq1start + ", seq2=" + seq2start + ")";
    }
}
