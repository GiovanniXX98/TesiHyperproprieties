package it.univr.tesi.domain.idempotenza;

/**
 * Benchmark Idempotenza (2-Safety): StringSanitizer (Versione CORRETTA)
 * Rimuove spazi doppi e normalizza il testo.
 *
 * Proprietà di Idempotenza Funzionale:
 * sanitize(sanitize(x)).equals(sanitize(x))
 */
public class StringSanitizer {

    public static String sanitize(String input) {
        if (input == null) return "";
        // Riduce spazi multipli a spazio singolo e trimma
        return input.trim().replaceAll("\\s+", " ");
    }
}
