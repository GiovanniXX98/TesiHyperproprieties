package it.univr.tesi.domain.determinismo;

import java.util.Objects;

/**
 * Benchmark Determinismo (2-Safety): StateHasher (Versione CORRETTA)
 * Funzione pura deterministica sui campi invarianti dello stato.
 */
public class StateHasher {

    public final String entityId;
    public final long version;

    public StateHasher(String entityId, long version) {
        this.entityId = entityId;
        this.version = version;
    }

    public int computeHash() {
        return Objects.hash(entityId, version);
    }
}
