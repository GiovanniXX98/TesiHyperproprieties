package it.univr.tesi.next.buggy;

import it.univr.tesi.models.Relation;
import it.univr.tesi.domain.Document;

/**
 * Property: Symmetric Relation (Violation)
 * Check is asymmetric based on which document is 'a'.
 */
public class BuggySymmetricDistance implements Relation {
    @Override
    public boolean test(Object a, Object b) {
        Document d1 = (Document) a;
        Document d2 = (Document) b;
        // Violazione: se d1 è più lungo di d2 la soglia è diversa
        if (d1.content.length() > d2.content.length()) {
            return d1.content.length() - d2.content.length() < 10;
        } else {
            return d2.content.length() - d1.content.length() < 5;
        }
    }

    @Override
    public String getName() {
        return "BuggySymmetricDistance";
    }
}
