package it.univr.tesi.next.buggy;

import it.univr.tesi.models.Funzione;
import it.univr.tesi.domain.ShippingPackage;

/**
 * Property: Homomorphism (Violation)
 * f(x) = x + 1 does not preserve multiplication.
 */
public class BuggyHomomorphicFunction implements Funzione {
    @Override
    public Object apply(Object obj) {
        ShippingPackage p = (ShippingPackage) obj;
        // Violazione: f(x) = x + 1. f(x*y) = x*y+1, f(x)*f(y) = (x+1)*(y+1) = x*y+x+y+1.
        return p.weight + 1.0;
    }

    @Override
    public String getName() {
        return "BuggyHomomorphicFunction";
    }
}
