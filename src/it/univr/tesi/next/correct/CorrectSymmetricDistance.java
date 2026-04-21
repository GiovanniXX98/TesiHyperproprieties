package it.univr.tesi.next.correct;

import it.univr.tesi.models.Relation;
import it.univr.tesi.domain.Document;

/**
 * Property: Symmetric Relation
 * R(a, b) = R(b, a)
 */
public class CorrectSymmetricDistance implements Relation {
    @Override
    public boolean test(Object a, Object b) {
        Document d1 = (Document) a;
        Document d2 = (Document) b;
        // Simmetrico: differenza di lunghezza contenuta
        return Math.abs(d1.content.length() - d2.content.length()) < 10;
    }

    @Override
    public String getName() {
        return "CorrectSymmetricDistance";
    }
}
