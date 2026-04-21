package it.univr.tesi.next.buggy;

import it.univr.tesi.models.BiFunzione;
import it.univr.tesi.domain.Document;

/**
 * Property: Associativity (Violation)
 * Merge logic depends on the length of the first operand in a way that breaks associativity.
 */
public class BuggyAssociativeMerger implements BiFunzione {
    @Override
    public Object apply(Object a, Object b) {
        Document d1 = (Document) a;
        Document d2 = (Document) b;
        // Violazione: aggiunge un prefisso dipendente dalla lunghezza di d1
        String separator = (d1.content.length() > 5) ? ">>" : ">";
        return new Document(d1.content + separator + d2.content);
    }

    @Override
    public String getName() {
        return "BuggyAssociativeMerger";
    }
}
