package it.univr.tesi.next.correct;

import it.univr.tesi.models.Funzione;
import it.univr.tesi.domain.ShippingPackage;

/**
 * Property: Homomorphism
 * f(x * y) = f(x) * f(y)
 * Scenario: x and y are weights, operation is multiplication.
 */
public class CorrectHomomorphicFunction implements Funzione {
    @Override
    public Object apply(Object obj) {
        ShippingPackage p = (ShippingPackage) obj;
        // Omonorfismo rispetto alla moltiplicazione: f(x) = x^2
        return p.weight * p.weight;
    }

    @Override
    public String getName() {
        return "CorrectHomomorphicFunction";
    }
}
