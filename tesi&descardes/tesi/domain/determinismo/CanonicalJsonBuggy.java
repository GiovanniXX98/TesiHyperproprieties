package it.univr.tesi.domain.determinismo;

import java.util.Map;

/**
 * Benchmark Determinismo (2-Safety): CanonicalJsonBuggy (Versione BUGGY)
 *
 * BUG: Itera sui dati senza ordinamento canonico, esponendo l'ordine non
 * deterministico
 * delle tabelle hash sottostanti.
 *
 * Violazione di Determinismo (2-Safety):
 * Due mappe contenenti gli stessi identici elementi {"a": "1", "b": "2"}
 * inseriti in ordine differente o con collisioni diverse producono
 * serializzazioni
 * con sequenze di campi diverse:
 * map1 -> {"a":"1","b":"2"}
 * map2 -> {"b":"2","a":"1"}
 * Nonostante map1.equals(map2), serialize(map1) != serialize(map2),
 * compromettendo la verifica di firme digitali o hash crittografici.
 */
public class CanonicalJsonBuggy {

    public static String serialize(Map<String, String> data) {
        // non creo la tree map ordinata
        if (data == null)
            return "{}";
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        // BUG: Itera direttamente sulla mappa senza garantire ordine canonico
        for (Map.Entry<String, String> e : data.entrySet()) {
            if (!first)
                sb.append(",");
            sb.append("\"").append(e.getKey()).append("\":\"").append(e.getValue()).append("\"");
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }
}
