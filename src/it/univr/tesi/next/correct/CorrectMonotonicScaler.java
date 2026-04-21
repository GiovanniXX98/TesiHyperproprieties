package it.univr.tesi.next.correct;

import it.univr.tesi.models.Funzione;
import it.univr.tesi.domain.ShippingPackage;

/**
 * Property: Monotonicity
 * Formula: x2 <= x1 => f(x2) <= f(x1)
 */
public class CorrectMonotonicScaler implements Funzione {
    @Override
    public Object apply(Object obj) {
        ShippingPackage p = (ShippingPackage) obj;
        return p.weight * 1.5;
    }

    @Override
    public String getName() {
        return "CorrectMonotonicScaler";
    }
}
