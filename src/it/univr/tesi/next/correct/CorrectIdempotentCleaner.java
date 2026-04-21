package it.univr.tesi.next.correct;

import it.univr.tesi.models.Funzione;
import it.univr.tesi.domain.Document;

/**
 * Property: Idempotence
 * f(f(x)) = f(x)
 */
public class CorrectIdempotentCleaner implements Funzione {
    @Override
    public Object apply(Object obj) {
        Document d = (Document) obj;
        // Idempotente: trim degli spazi
        return new Document(d.content.trim());
    }

    @Override
    public String getName() {
        return "CorrectIdempotentCleaner";
    }
}
