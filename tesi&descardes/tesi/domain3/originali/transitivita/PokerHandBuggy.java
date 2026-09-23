package it.univr.tesi.domain2.transitivita;

import java.util.Comparator;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: PokerHand (Versione BUGGY)
 * Origine: PokerHand-false.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): SODDISFATTA
 * - 3-Safety (Transitività di > 0): VIOLATA!
 * - 3-Safety (Transitività di equivalenza): VIOLATA!
 *
 * BUG: Quando viene rilevato che o1 oppure o2 ha un Full House:
 * `if ((tripleCount1 > 1) || ... || (tripleCount2 > 1) || ...)`
 * entra nel ramo e calcola direttamente `higherTriple1 - o2.higherTriple`,
 * anche se o2 NON ha un full house (in quel caso o2.fullHouseTriple è -1).
 * Ciò produce salti di ordinamento arbitrari che rompono completamente la transitività (3-Safety).
 */
public class PokerHandBuggy implements Comparable<PokerHandBuggy>, Comparator<PokerHandBuggy> {

    public final int fourOfAKindRank; // -1 se assente
    public final int fullHouseTriple; // -1 se assente
    public final int fullHousePair;   // -1 se assente
    public final int highCard;

    public PokerHandBuggy(int fourOfAKindRank, int fullHouseTriple, int fullHousePair, int highCard) {
        this.fourOfAKindRank = fourOfAKindRank;
        this.fullHouseTriple = fullHouseTriple;
        this.fullHousePair = fullHousePair;
        this.highCard = highCard;
    }

    @Override
    public int compare(PokerHandBuggy o1, PokerHandBuggy o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        // 1. Four of a kind
        if (o1.fourOfAKindRank != -1 || o2.fourOfAKindRank != -1) {
            if (o1.fourOfAKindRank == o2.fourOfAKindRank) {
                return o1.highCard - o2.highCard;
            }
            return o1.fourOfAKindRank - o2.fourOfAKindRank;
        }

        // 2. Full house (BUG originale da Descartes)
        boolean o1HasTriple = o1.fullHouseTriple != -1;
        boolean o2HasTriple = o2.fullHouseTriple != -1;

        // BUG: entra se ALMENO UNO ha un tris, ma sottrae o2.fullHouseTriple che potrebbe essere -1!
        if (o1HasTriple || o2HasTriple) {
            int higherTriple1 = o1.fullHouseTriple;
            int higherTriple2 = o2.fullHouseTriple;

            if (higherTriple1 == higherTriple2) {
                return o1.fullHousePair - o2.fullHousePair;
            }
            return higherTriple1 - higherTriple2; // BUG: sottrazione indebita se uno dei due è -1
        }

        return o1.highCard - o2.highCard;
    }

    @Override
    public int compareTo(PokerHandBuggy other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "PokerHandBuggy(4k=" + fourOfAKindRank + ", full=(" + fullHouseTriple + "," + fullHousePair + "), high=" + highCard + ")";
    }
}
