package it.univr.tesi.next.buggy;

import it.univr.tesi.models.Relation;
import it.univr.tesi.domain.PriorityTask;

/**
 * Property: Asymmetric Relation (Violation)
 * Allows equality, making it non-asymmetric for a=b.
 */
public class BuggyAsymmetricPrecedence implements Relation {
    @Override
    public boolean test(Object a, Object b) {
        PriorityTask t1 = (PriorityTask) a;
        PriorityTask t2 = (PriorityTask) b;
        // Violazione: l'uso di <= permette R(a, a), violando l'asimmetria
        return t1.id <= t2.id;
    }

    @Override
    public String getName() {
        return "BuggyAsymmetricPrecedence";
    }
}
