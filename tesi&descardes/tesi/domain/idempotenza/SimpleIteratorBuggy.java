package it.univr.tesi.domain.idempotenza;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Iteratore BUGGY: hasNext() ha un side-effect che avanza il cursore.
 *
 * Proprietà di 2-safety (idempotenza) VIOLATA:
 * Chiamare hasNext() due volte senza next() produce lo stesso valore di ritorno (true),
 * ma ALTERA lo stato interno: il cursore avanza ad ogni chiamata, causando
 * la perdita (skip) di elementi quando si chiama successivamente next().
 *
 * Una SINGOLA chiamata a hasNext() seguita da next() appare perfettamente corretta.
 * Il bug emerge SOLO osservando k≥2 invocazioni di hasNext() sullo stesso stato.
 */
public class SimpleIteratorBuggy implements Iterator<Integer> {

    private final int[] data;
    private int cursor = 0;

    public SimpleIteratorBuggy(int[] data) {
        this.data = data.clone();
    }

    @Override
    public boolean hasNext() {
        // BUG: avanza il cursore come effetto collaterale!
        // Prima chiamata: cursor=0 → restituisce true, cursor diventa 1
        // Seconda chiamata (senza next()): cursor=1 → restituisce true, cursor diventa 2
        // L'elemento data[0] è stato "saltato" senza essere mai restituito da next()
        if (cursor < data.length) {
            cursor++;
            return true;
        }
        return false;
    }

    @Override
    public Integer next() {
        if (cursor == 0) throw new NoSuchElementException();
        // Restituisce l'elemento alla posizione cursor-1
        // Ma se hasNext() è stato chiamato più volte, cursor è avanzato troppo
        return data[cursor - 1];
    }
}
