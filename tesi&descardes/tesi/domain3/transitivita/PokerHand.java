package it.univr.tesi.domain3.transitivita;
public class PokerHand {
    public int rank;
    public int val1;
    public int val2;
    public int compare(PokerHand o1, PokerHand o2) {
        if (o1.rank > o2.rank) return 1;
        else {
            if (o1.rank < o2.rank) return -1;
            else {
                if (o1.val1 > o2.val1) return 1;
                else {
                    if (o1.val1 < o2.val1) return -1;
                    else {
                        if (o1.val2 > o2.val2) return 1;
                        else {
                            if (o1.val2 < o2.val2) return -1;
                            else return 0;
                        }
                    }
                }
            }
        }
    }
}
