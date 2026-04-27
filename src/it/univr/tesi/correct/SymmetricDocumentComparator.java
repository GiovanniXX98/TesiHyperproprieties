package it.univr.tesi.correct;

import it.univr.tesi.domain.*;
import it.univr.tesi.models.*;

public class SymmetricDocumentComparator implements Relation {
    public boolean test(Object a, Object b) {
        if (a == null || b == null)
            return a == b;
        // Uso di getClass() garantisce simmetria nell'ereditarietà
        if (a.getClass() != b.getClass())
            return false;
        return a.equals(b) && b.equals(a);
    }

    public String getName() {
        return "SymmetricDoc (Symmetric)";
    }
}
