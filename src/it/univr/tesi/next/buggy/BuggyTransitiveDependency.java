package it.univr.tesi.next.buggy;

import it.univr.tesi.models.Relation;
import it.univr.tesi.domain.PriorityTask;

/**
 * Property: Transitive Relation (Violation)
 * Inequality is not transitive.
 */
public class BuggyTransitiveDependency implements Relation {
    @Override
    public boolean test(Object a, Object b) {
        PriorityTask t1 = (PriorityTask) a;
        PriorityTask t2 = (PriorityTask) b;
        // Violazione: != non è transitiva (A != B e B != A non implica A != A)
        return t1.id != t2.id;
    }

    @Override
    public String getName() {
        return "BuggyTransitiveDependency";
    }
}
