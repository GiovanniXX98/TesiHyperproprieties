package it.univr.tesi.domain.non_interferenza;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Collezione BUGGY: tutti gli iteratori condividono un cursore globale.
 * Strutturalmente identico a TcpStackBuggy: lo stato mutabile condiviso
 * (globalCursor) causa leakage di informazione tra iteratori distinti.
 *
 * Proprietà di 2-safety (non-interferenza) VIOLATA:
 * Avanzare l'iteratore 1 modifica il globalCursor, causando
 * l'iteratore 2 a partire da una posizione errata (non da 0).
 *
 * Un SINGOLO iteratore isolato funziona perfettamente.
 * Il bug emerge SOLO quando si osservano k≥2 iteratori sulla stessa collezione.
 */
public class SharedCollectionBuggy implements Iterable<Integer> {

    private final int[] data;
    // BUG: cursore globale condiviso tra TUTTI gli iteratori.
    // Analogo al globalCounter di TcpStackBuggy.
    private int globalCursor = 0;

    public SharedCollectionBuggy(int[] data) {
        this.data = data.clone();
    }

    @Override
    public Iterator<Integer> iterator() {
        // BUG: tutti gli iteratori leggono e scrivono sullo stesso globalCursor.
        // Iteratore 1 chiama next() → legge data[0], globalCursor = 1
        // Iteratore 2 chiama next() → legge data[1] (invece di data[0]!), globalCursor = 2
        return new Iterator<Integer>() {
            @Override
            public boolean hasNext() {
                return globalCursor < data.length;
            }

            @Override
            public Integer next() {
                if (!hasNext()) throw new NoSuchElementException();
                return data[globalCursor++];
            }
        };
    }
}
