package it.univr.tesi.domain3.transitivita;
public class PokerHandBuggy {
    public int rank;
    public int val1;
    public int val2;
    public int compare(PokerHandBuggy o1, PokerHandBuggy o2) {
        if (o1.rank == -1) {
            if (o2.rank == -1) {
                if (o1.val1 == -1) {
                    if (o2.val1 == -1) {
                        if (o1.val2 > o2.val2) return 1;
                        if (o1.val2 < o2.val2) return -1;
                        return 0;
                    }
                }
                if (o1.val1 == o2.val1) {
                    if (o1.val2 > o2.val2) return 1;
                    if (o1.val2 < o2.val2) return -1;
                    return 0;
                }
                if (o1.val1 - o2.val1 > 0) return 1;
                if (o1.val1 - o2.val1 < 0) return -1;
                return 0;
            }
        }
        if (o1.rank == o2.rank) {
            if (o1.val1 > o2.val1) return 1;
            if (o1.val1 < o2.val1) return -1;
            return 0;
        }
        if (o1.rank > o2.rank) return 1;
        return -1;
    }
    }
}
