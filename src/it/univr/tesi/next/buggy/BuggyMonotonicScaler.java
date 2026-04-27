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
        // Violazione: se d1 è più lungo di d2 la soglia è diversa
        if (w > 50.0) {
            return w * 1.2; 
        }
        return w * 1.5;
    }

    @Override
    public String getName() {
        return "BuggyMonotonicScaler";
    }
}
