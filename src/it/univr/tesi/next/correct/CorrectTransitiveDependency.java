package it.univr.tesi.next.correct;

import it.univr.tesi.models.Relation;
import it.univr.tesi.domain.PriorityTask;

/**
 * Property: Transitive Relation
 * R(a, b) and R(b, c) => R(a, c)
 */
public class CorrectTransitiveDependency implements Relation {
    @Override
    public boolean test(Object a, Object b) {
        PriorityTask t1 = (PriorityTask) a;
        PriorityTask t2 = (PriorityTask) b;
        // Transitivo: operatore <
        return t1.id < t2.id;
    }

    @Override
    public String getName() {
        return "CorrectTransitiveDependency";
    }
}
