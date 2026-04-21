package it.univr.tesi.next.correct;

import it.univr.tesi.models.Relation;
import it.univr.tesi.domain.PriorityTask;

/**
 * Property: Asymmetric Relation
 * R(a, b) => !R(b, a)
 */
public class CorrectAsymmetricPrecedence implements Relation {
    @Override
    public boolean test(Object a, Object b) {
        PriorityTask t1 = (PriorityTask) a;
        PriorityTask t2 = (PriorityTask) b;
        // Asimmetrico: ordine stretto su ID
        return t1.id < t2.id;
    }

    @Override
    public String getName() {
        return "CorrectAsymmetricPrecedence";
    }
}
