package it.univr.tesi.domain.idempotenza;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Iteratore CORRETTO: hasNext() è idempotente.
 * Chiamare hasNext() più volte senza next() restituisce sempre lo stesso risultato
 * senza alterare lo stato interno dell'iteratore.
 *
 * Proprietà di 2-safety (idempotenza) soddisfatta:
 * ⟨ stato₁ = stato₂ ⟩ hasNext() ⟨ ret₁ = ret₂ ⟩
 */
public class SimpleIterator implements Iterator<Integer> {

    private final int[] data;
    private int cursor = 0;

    public SimpleIterator(int[] data) {
        this.data = data.clone();
    }

    @Override
    public boolean hasNext() {
        // Nessun side-effect: il cursore non viene modificato.
        // Questa chiamata è pura e idempotente.
        return cursor < data.length;
    }

    @Override
    public Integer next() {
        if (!hasNext()) throw new NoSuchElementException();
        return data[cursor++];
    }
}
