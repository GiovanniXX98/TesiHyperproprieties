package it.univr.tesi.next.buggy;

import it.univr.tesi.models.Funzione;
import it.univr.tesi.domain.Document;

/**
 * Property: Idempotence (Violation)
 * Adds a suffix every time, so f(f(x)) != f(x).
 */
public class BuggyIdempotentCleaner implements Funzione {
    @Override
    public Object apply(Object obj) {
        Document d = (Document) obj;
        // Violazione: aggiunge un punto alla fine ad ogni chiamata
        return new Document(d.content + ".");
    }

    @Override
    public String getName() {
        return "BuggyIdempotentCleaner";
    }
}
