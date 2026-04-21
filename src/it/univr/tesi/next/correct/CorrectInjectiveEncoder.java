package it.univr.tesi.next.correct;

import it.univr.tesi.models.Funzione;
import it.univr.tesi.domain.EcommerceOrder;
import it.univr.tesi.domain.OrderTrackingId;

/**
 * Property: Injectivity
 * x1 != x2 => f(x1) != f(x2)
 */
public class CorrectInjectiveEncoder implements Funzione {
    @Override
    public Object apply(Object obj) {
        EcommerceOrder o = (EcommerceOrder) obj;
        // Tracking ID unico basato su ID ordine e store
        return new OrderTrackingId("TRK-" + o.orderId + "-" + o.storeCode);
    }

    @Override
    public String getName() {
        return "CorrectInjectiveEncoder";
    }
}
