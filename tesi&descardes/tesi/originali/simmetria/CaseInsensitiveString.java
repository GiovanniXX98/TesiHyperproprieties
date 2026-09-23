package it.univr.tesi.domain.simmetria;

import java.util.Objects;

/**
 * Benchmark Simmetria (2-Safety): CaseInsensitiveString (Versione CORRETTA)
 * Confronta solo con altre istanze di CaseInsensitiveString, preservando la simmetria.
 */
public class CaseInsensitiveString {
    public final String s;

    public CaseInsensitiveString(String s) {
        this.s = (s == null) ? "" : s;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CaseInsensitiveString)) return false;
        CaseInsensitiveString cis = (CaseInsensitiveString) o;
        return s.equalsIgnoreCase(cis.s);
    }

    @Override
    public int hashCode() {
        return Objects.hash(s.toLowerCase());
    }

    @Override
    public String toString() {
        return "CIS('" + s + "')";
    }
}
