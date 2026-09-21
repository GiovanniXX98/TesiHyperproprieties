package it.univr.tesi.domain.determinismo;

import java.util.Map;
import java.util.TreeMap;

/**
 * Benchmark Determinismo (2-Safety): CanonicalJson (Versione CORRETTA)
 * Serializzazione canonica deterministica per firme digitali e hashing.
 * 
 * Trasformazione mappa java in json in modo deterministico
 * 
 * Specifica CHL (2-Safety / Determinismo):
 * ⟨ map₁ = map₂ ⟩ serialize() ⟨ out₁ = out₂ ⟩
 */
public class CanonicalJson {

    public static String serialize(Map<String, String> data) {
        if (data == null)
            return "{}";
        // Ordina le chiavi alfabeticamente in modo canonico e deterministico
        TreeMap<String, String> sorted = new TreeMap<>(data);
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, String> e : sorted.entrySet()) {
            if (!first)
                sb.append(",");
            sb.append("\"").append(e.getKey()).append("\":\"").append(e.getValue()).append("\"");
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }
}
