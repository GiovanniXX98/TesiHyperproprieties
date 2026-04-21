package it.univr.tesi.next.correct;

import it.univr.tesi.models.Relation;
import it.univr.tesi.domain.PriorityTask;

/**
 * Property: Anti-symmetric Relation
 * R(a, b) and R(b, a) => a = b
 */
public class CorrectAntiSymmetricOrder implements Relation {
    @Override
    public boolean test(Object a, Object b) {
        PriorityTask t1 = (PriorityTask) a;
        PriorityTask t2 = (PriorityTask) b;
        // Anti-simmetrico: basato sull'ID univoco
        return t1.id <= t2.id;
    }

    @Override
    public String getName() {
        return "CorrectAntiSymmetricOrder";
    }
}
