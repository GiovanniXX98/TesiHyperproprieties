package it.univr.tesi.domain2.antisimmetria;

import java.util.Comparator;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: Match (Versione BUGGY)
 * Origine: Match-false.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): VIOLATA!
 * - 3-Safety (Transitività di equivalenza): VIOLATA!
 *
 * BUG: Le condizioni di uguaglianza e disuguaglianza su seq1start e seq2start
 * si sovrappongono in modo asimmetrico:
 * Se o1.score == o2.score e o1.seq1start < o2.seq1start && o1.seq2start < o2.seq2start,
 * compare(o1, o2) restituisce -1, mentre compare(o2, o1) cade nel ramo negato e restituisce 0!
 * Ciò viola l'antisimmetria: sgn(-1) != -sgn(0).
 */
public class MatchBuggy implements Comparable<MatchBuggy>, Comparator<MatchBuggy> {

    public final int score;
    public final int seq1start;
    public final int seq2start;

    public MatchBuggy(int score, int seq1start, int seq2start) {
        this.score = score;
        this.seq1start = seq1start;
        this.seq2start = seq2start;
    }

    @Override
    public int compare(MatchBuggy o1, MatchBuggy o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        if (o1.score > o2.score)
            return -1;
        if ((o1.score == o2.score) && ((o1.seq1start < o2.seq1start) && (o1.seq2start < o2.seq2start)))
            return -1;
        if ((o1.score == o2.score) && !((o1.seq1start < o2.seq1start) && (o1.seq2start < o2.seq2start)))
            return 0; // BUG: cattura troppi casi non simmetrici restituendo 0
        return 1;
    }

    @Override
    public int compareTo(MatchBuggy other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "MatchBuggy(score=" + score + ", seq1=" + seq1start + ", seq2=" + seq2start + ")";
    }
}
