package it.univr.tesi.next.buggy;

import it.univr.tesi.models.Relation;
import it.univr.tesi.domain.PriorityTask;

/**
 * Property: Anti-symmetric Relation (Violation)
 * Uses priority level which is not unique per task.
 */
public class BuggyAntiSymmetricOrder implements Relation {
    @Override
    public boolean test(Object a, Object b) {
        PriorityTask t1 = (PriorityTask) a;
        PriorityTask t2 = (PriorityTask) b;
        // Violazione: se due task hanno la stessa priorità, R(a,b) e R(b,a) sono veri
        // ma i task sono diversi (ID diversi).
        return t1.priority.level <= t2.priority.level;
    }

    @Override
    public String getName() {
        return "BuggyAntiSymmetricOrder";
    }
}
