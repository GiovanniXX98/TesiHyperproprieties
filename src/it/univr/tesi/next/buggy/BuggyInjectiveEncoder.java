package it.univr.tesi.next.buggy;

import it.univr.tesi.models.Funzione;
import it.univr.tesi.domain.EcommerceOrder;
import it.univr.tesi.domain.OrderTrackingId;

/**
 * Property: Injectivity (Violation)
 * Collisions due to modulo operation on ID.
 */
public class BuggyInjectiveEncoder implements Funzione {
    @Override
    public Object apply(Object obj) {
        EcommerceOrder o = (EcommerceOrder) obj;
        // Violazione: usa modulo 10 sull'ID, causando collisioni frequenti
        int reducedId = o.orderId % 10;
        return new OrderTrackingId("TRK-" + reducedId);
    }

    @Override
    public String getName() {
        return "BuggyInjectiveEncoder";
    }
}
