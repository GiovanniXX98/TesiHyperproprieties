package it.univr.tesi.next.correct;

import it.univr.tesi.models.Funzione;
import it.univr.tesi.domain.UserSession;

/**
 * Property: Determinism
 * x1 = x2 => f(x1) = f(x2)
 */
public class CorrectDeterministicHasher implements Funzione {
    @Override
    public Object apply(Object obj) {
        UserSession s = (UserSession) obj;
        return (s.userId + s.startTime).hashCode();
    }

    @Override
    public String getName() {
        return "CorrectDeterministicHasher";
    }
}
