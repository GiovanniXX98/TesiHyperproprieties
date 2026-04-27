package it.univr.tesi.buggy;

import it.univr.tesi.domain.*;
import it.univr.tesi.models.*;

public class BuggySymmetryDocs implements Relation {
    public boolean test(Object a, Object b) {
        // controllo caso se l'oggetto e nullo
        if (a == null)
            return b == null;
        // BUG: Usa equals() degli oggetti che implementano logicamente simmetria errata
        // faccio equals errato solo in un verso

        if (a.equals(b)) {
            return b.equals(a);
        } else {
            return false;
        }
    }

    public String getName() {
        return "BuggySymmetryDocs (Symmetry Violation)";
    }
}
