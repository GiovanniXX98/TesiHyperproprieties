package it.univr.tesi.domain2.transitivita;

import java.util.Comparator;

/**
 * Benchmark Descartes (PLDI 2016) - StackOverflow: PokerHand (Versione CORRETTA)
 * Origine: PokerHand-true.java
 *
 * Proprietà relazionali:
 * - 2-Safety (Antisimmetria): [SODDISFATTA]
 * - 3-Safety (Transitività): [SODDISFATTA]
 * - 3-Safety (Transitività equivalenza): [SODDISFATTA]
 */
public class PokerHand implements Comparable<PokerHand>, Comparator<PokerHand> {

    public final int fourOfAKindRank; // -1 se assente, altrimenti 0..12
    public final int fullHouseTriple; // -1 se assente
    public final int fullHousePair;   // -1 se assente
    public final int highCard;        // 0..12

    public PokerHand(int fourOfAKindRank, int fullHouseTriple, int fullHousePair, int highCard) {
        this.fourOfAKindRank = fourOfAKindRank;
        this.fullHouseTriple = fullHouseTriple;
        this.fullHousePair = fullHousePair;
        this.highCard = highCard;
    }

    @Override
    public int compare(PokerHand o1, PokerHand o2) {
        if (o1 == null && o2 == null) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;

        // 1. Four of a kind
        boolean o1Four = o1.fourOfAKindRank != -1;
        boolean o2Four = o2.fourOfAKindRank != -1;
        if (o1Four || o2Four) {
            if (o1Four && o2Four) {
                if (o1.fourOfAKindRank != o2.fourOfAKindRank) {
                    return o1.fourOfAKindRank - o2.fourOfAKindRank;
                }
                return o1.highCard - o2.highCard;
            }
            return o1Four ? 1 : -1;
        }

        // 2. Full house
        boolean o1Full = o1.fullHouseTriple != -1 && o1.fullHousePair != -1;
        boolean o2Full = o2.fullHouseTriple != -1 && o2.fullHousePair != -1;
        if (o1Full && o2Full) {
            if (o1.fullHouseTriple != o2.fullHouseTriple) {
                return o1.fullHouseTriple - o2.fullHouseTriple;
            }
            if (o1.fullHousePair != o2.fullHousePair) {
                return o1.fullHousePair - o2.fullHousePair;
            }
            return 0;
        }
        if (o1Full) return 1;
        if (o2Full) return -1;

        // 3. High card
        return o1.highCard - o2.highCard;
    }

    @Override
    public int compareTo(PokerHand other) {
        return compare(this, other);
    }

    @Override
    public String toString() {
        return "PokerHand(4k=" + fourOfAKindRank + ", full=(" + fullHouseTriple + "," + fullHousePair + "), high=" + highCard + ")";
    }
}
