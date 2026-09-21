package it.univr.tesi.domain.determinismo;

import java.util.Objects;

/**
 * Benchmark Determinismo (2-Safety): StateHasherBuggy (Versione BUGGY)
 *
 * BUG: Include nel calcolo dell'hash un contatore di chiamate mutabile o dipendente dal runtime,
 * per cui due chiamate consecutive sullo stesso oggetto con lo stesso stato
 * producono hashcode differenti!
 *
 * Violazione di Determinismo (2-Safety):
 * ⟨ state₁ = state₂ ⟩ computeHash() ⟨ hash₁ ≠ hash₂ ⟩
 */
public class StateHasherBuggy {

    public final String entityId;
    public final long version;
    private int callCounter = 0;

    public StateHasherBuggy(String entityId, long version) {
        this.entityId = entityId;
        this.version = version;
    }

    public int computeHash() {
        // BUG: Inietta uno stato interno mutabile nel calcolo dell'hash
        callCounter++;
        return Objects.hash(entityId, version, callCounter);
    }
}
