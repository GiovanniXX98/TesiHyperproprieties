package it.univr.tesi.buggy;

import it.univr.tesi.domain.*;
import it.univr.tesi.models.*;

public class BuggyTaskPriority implements Relation {
    public boolean test(Object a, Object b) {
        Task tA = (Task) a;
        Task tB = (Task) b;
        // BUG: Se entrambi sono emergenze, entrambi hanno priorità sull'altro se do
        // scheduling o qualsiasi coda dove vedo due task con priorita uguale
        // questo controllo non funziona o meglio viene data precedenza ad A
        // considerando che avere id minore vuol dire avere precedenza
        if (tA.isEmergency)
            return true;
        if (tB.isEmergency)
            return true;
        return tA.id < tB.id;
    }

    public String getName() {
        return "BuggyTaskPriority (Asymmetry Violation)";
    }
}
