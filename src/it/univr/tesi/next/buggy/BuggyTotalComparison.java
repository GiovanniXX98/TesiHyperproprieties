package it.univr.tesi.next.buggy;

import it.univr.tesi.models.Relation;
import it.univr.tesi.domain.ShippingPackage;

/**
 * Property: Total Relation (Violation)
 * Strict comparison fails when objects are equal.
 */
public class BuggyTotalComparison implements Relation {
    @Override
    public boolean test(Object a, Object b) {
        ShippingPackage p1 = (ShippingPackage) a;
        ShippingPackage p2 = (ShippingPackage) b;
        // Violazione: l'ordine stretto < non è totale perché non copre il caso a == b
        return p1.weight < p2.weight;
    }

    @Override
    public String getName() {
        return "BuggyTotalComparison";
    }
}
