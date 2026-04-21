package it.univr.tesi.next.buggy;

import it.univr.tesi.models.Funzione;
import it.univr.tesi.domain.ShippingPackage;

/**
 * Property: Monotonicity (Violation)
 * Subtle drop at weight 50.
 */
public class BuggyMonotonicScaler implements Funzione {
    @Override
    public Object apply(Object obj) {
        ShippingPackage p = (ShippingPackage) obj;
        double w = p.weight;
        // Violazione: a 50kg il prezzo scende invece di salire
        if (Math.abs(w - 50.0) < 0.01) {
            return 72.0; 
        }
        return w * 1.5;
    }

    @Override
    public String getName() {
        return "BuggyMonotonicScaler";
    }
}
