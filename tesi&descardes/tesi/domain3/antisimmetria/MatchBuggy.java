package it.univr.tesi.domain3.antisimmetria;
public class MatchBuggy {
    public int score;
    public int compare(MatchBuggy o1, MatchBuggy o2) {
        int diff = o1.score - o2.score;
        return diff;
    }
}
