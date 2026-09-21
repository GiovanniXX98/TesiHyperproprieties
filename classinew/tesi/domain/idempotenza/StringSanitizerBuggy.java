package it.univr.tesi.domain.idempotenza;

/**
 * Benchmark Idempotenza (2-Safety): StringSanitizerBuggy (Versione BUGGY)
 *
 * BUG: Esegue escaping ingenuo dei caratteri speciali senza verificare se sono già escaped.
 * Esempio:
 * sanitize("A & B") -> "A &amp; B"
 * Seconda applicazione:
 * sanitize("A &amp; B") -> "A &amp;amp; B"!
 *
 * Violazione di idempotenza (2-Safety):
 * f(f(x)) != f(x). Ogni passaggio altera nuovamente l'output.
 */
public class StringSanitizerBuggy {

    public static String sanitize(String input) {
        if (input == null) return "";
        // BUG: Sostituisce ricorsivamente & anche nelle entità già generate!
        return input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
