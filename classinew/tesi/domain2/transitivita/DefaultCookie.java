package it.univr.tesi.domain2.transitivita;

import java.util.Objects;

/**
 * Benchmark Descartes (PLDI 2016) - Industrial: Netty DefaultCookie (Versione CORRETTA)
 * Origine: DefaultCookie.java
 *
 * Proprietà relazionali su equals():
 * - 2-Safety (Simmetria): x.equals(y) <=> y.equals(x) [SODDISFATTA]
 * - 2-Safety (Consistenza / Idempotenza): chiamate ripetute danno stesso esito [SODDISFATTA]
 * - 3-Safety (Transitività): x.equals(y) && y.equals(z) => x.equals(z) [SODDISFATTA]
 */
public class DefaultCookie {

    public final String name;
    public final String domain;
    public final String path;

    public DefaultCookie(String name, String domain, String path) {
        this.name = (name == null) ? "" : name;
        this.domain = domain;
        this.path = path;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof DefaultCookie)) return false;

        DefaultCookie other = (DefaultCookie) obj;

        // Nome case-insensitive
        if (!this.name.equalsIgnoreCase(other.name)) {
            return false;
        }

        // Path case-sensitive (null-safe)
        if (!Objects.equals(this.path, other.path)) {
            return false;
        }

        // Domain case-insensitive (null-safe)
        if (this.domain == null) {
            return other.domain == null;
        } else if (other.domain == null) {
            return false;
        } else {
            return this.domain.equalsIgnoreCase(other.domain);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase(), domain != null ? domain.toLowerCase() : null, path);
    }

    @Override
    public String toString() {
        return "DefaultCookie(name='" + name + "', domain='" + domain + "', path='" + path + "')";
    }
}
