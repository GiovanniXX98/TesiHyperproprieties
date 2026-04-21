package it.univr.tesi.next.correct;

import it.univr.tesi.models.BiFunzione;
import it.univr.tesi.domain.Document;

/**
 * Property: Associativity
 * f(f(a, b), c) = f(a, f(b, c))
 */
public class CorrectAssociativeMerger implements BiFunzione {
    @Override
    public Object apply(Object a, Object b) {
        Document d1 = (Document) a;
        Document d2 = (Document) b;
        // Associativo: concatenazione di stringhe
        return new Document(d1.content + d2.content);
    }

    @Override
    public String getName() {
        return "CorrectAssociativeMerger";
    }
}
