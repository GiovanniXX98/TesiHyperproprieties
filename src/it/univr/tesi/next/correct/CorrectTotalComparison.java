package it.univr.tesi.next.correct;

import it.univr.tesi.models.Relation;
import it.univr.tesi.domain.ShippingPackage;

/**
 * Property: Total Relation
 * R(a, b) or R(b, a)
 */
public class CorrectTotalComparison implements Relation {
    @Override
    public boolean test(Object a, Object b) {
        ShippingPackage p1 = (ShippingPackage) a;
        ShippingPackage p2 = (ShippingPackage) b;
        // Totale: ogni coppia di pesi è confrontabile
        return p1.weight <= p2.weight;
    }

    @Override
    public String getName() {
        return "CorrectTotalComparison";
    }
}
