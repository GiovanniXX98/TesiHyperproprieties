package it.univr.tesi.domain2.transitivita;

import java.util.Objects;

/**
 * Benchmark Descartes (PLDI 2016) - Industrial: Netty DefaultCookie (Versione BUGGY)
 * Origine: DefaultCookie.java (in industrial/equals)
 *
 * Proprietà relazionali su equals():
 * - 2-Safety (Simmetria): SODDISFATTA (è simmetrico)
 * - 2-Safety (Consistenza): SODDISFATTA
 * - 3-Safety (Transitività di equals): VIOLATA!
 *
 * BUG: Quando uno dei cookie ha `domain` nullo (non specificato), viene trattato
 * come un wildcard che fa match con qualsiasi dominio:
 * A(name="c", domain=null) == B(name="c", domain="google.com") -> true
 * A(name="c", domain=null) == C(name="c", domain="yahoo.com")  -> true
 * Ma:
 * B(name="c", domain="google.com") == C(name="c", domain="yahoo.com") -> false!
 * Ciò viola la transitività di equals (3-Safety): A == B && A == C non implica B == C.
 */
public class DefaultCookieBuggy {

    public final String name;
    public final String domain;
    public final String path;

    public DefaultCookieBuggy(String name, String domain, String path) {
        this.name = (name == null) ? "" : name;
        this.domain = domain;
        this.path = path;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof DefaultCookieBuggy)) return false;

        DefaultCookieBuggy other = (DefaultCookieBuggy) obj;

        if (!this.name.equalsIgnoreCase(other.name)) {
            return false;
        }

        if (!Objects.equals(this.path, other.path)) {
            return false;
        }

        // BUG di transitività: null agisce da jolly/wildcard
        if (this.domain == null || other.domain == null) {
            return true; // Match permissivo: rompe la transitività!
        }

        return this.domain.equalsIgnoreCase(other.domain);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase(), path);
    }

    @Override
    public String toString() {
        return "DefaultCookieBuggy(name='" + name + "', domain='" + domain + "', path='" + path + "')";
    }
}
