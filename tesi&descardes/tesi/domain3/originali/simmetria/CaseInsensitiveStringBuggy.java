package it.univr.tesi.domain.simmetria;

import java.util.Objects;

/**
 * Benchmark Simmetria (2-Safety): CaseInsensitiveStringBuggy (Versione BUGGY)
 * Tratto dal classico Item 10 di Effective Java (Joshua Bloch).
 *
 * BUG: Tenta di interoperare ingenuamente con java.lang.String:
 * Se cis = new CaseInsensitiveStringBuggy("Test") e s = "test":
 * - cis.equals(s) restituisce TRUE (perché riconosce String e fa equalsIgnoreCase).
 * - s.equals(cis) restituisce FALSE (perché String.equals() non sa nulla di questa classe e rifiuta tipi non String).
 *
 * Risultato: cis.equals(s) != s.equals(cis), violazione flagrante di simmetria (2-Safety).
 */
public class CaseInsensitiveStringBuggy {
    public final String s;

    public CaseInsensitiveStringBuggy(String s) {
        this.s = (s == null) ? "" : s;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o instanceof CaseInsensitiveStringBuggy) {
            return s.equalsIgnoreCase(((CaseInsensitiveStringBuggy) o).s);
        }
        // BUG: tenta di essere 'accomodante' verso java.lang.String!
        if (o instanceof String) {
            return s.equalsIgnoreCase((String) o);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(s.toLowerCase());
    }

    @Override
    public String toString() {
        return "CISBuggy('" + s + "')";
    }
}
