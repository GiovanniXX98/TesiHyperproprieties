package it.univr.tesi.next.buggy;

import it.univr.tesi.models.Funzione;
import it.univr.tesi.domain.UserSession;
import java.util.Random;

/**
 * Property: Determinism (Violation)
 * Injects random noise occasionally.
 */
public class BuggyDeterministicHasher implements Funzione {
    private final Random random = new Random();

    @Override
    public Object apply(Object obj) {
        UserSession s = (UserSession) obj;
        int baseHash = (s.userId + s.startTime).hashCode();
        // Violazione: occasionalmente aggiunge un valore random (1% di probabilità)
        if (random.nextInt(100) == 0) {
            return baseHash + random.nextInt(10);
        }
        return baseHash;
    }

    @Override
    public String getName() {
        return "BuggyDeterministicHasher";
    }
}
