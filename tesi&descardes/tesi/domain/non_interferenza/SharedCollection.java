package it.univr.tesi.domain.non_interferenza;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Collezione CORRETTA: ogni iteratore ha il proprio cursore indipendente.
 * Due iteratori creati sulla stessa collezione non si influenzano reciprocamente.
 *
 * Proprietà di 2-safety (non-interferenza tra iteratori) soddisfatta:
 * ⟨ collection₁ = collection₂ ⟩ createIterator().next() ⟨ ret₁ = ret₂ ⟩
 *
 * Avanzare l'iteratore 1 non altera lo stato dell'iteratore 2.
 */
public class SharedCollection implements Iterable<Integer> {

    private final int[] data;

    public SharedCollection(int[] data) {
        this.data = data.clone();
    }

    @Override
    public Iterator<Integer> iterator() {
        // Ogni invocazione crea un iteratore con il proprio cursore locale.
        // Gli iteratori sono completamente indipendenti.
        return new Iterator<Integer>() {
            private int cursor = 0;

            @Override
            public boolean hasNext() {
                return cursor < data.length;
            }

            @Override
            public Integer next() {
                if (!hasNext()) throw new NoSuchElementException();
                return data[cursor++];
            }
        };
    }
}
