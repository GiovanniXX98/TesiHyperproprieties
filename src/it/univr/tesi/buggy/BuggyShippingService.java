package it.univr.tesi.buggy; 
import it.univr.tesi.domain.*; 
import it.univr.tesi.models.*;
public class BuggyShippingService implements Funzione {
    public Object apply(Object input) {
        ShippingPackage p = (ShippingPackage) input;
        if (p.weight < 50) return (long)(p.weight * 10);
        // BUG: Tariffa flat per pacchi pesanti troppo bassa
        // f(50kg) = 450. MA f(49.9kg) = 499.
        return (long)(450 + (p.weight - 50) * 15); 
    }
    public String getName() { return "BuggyShipping (Monotonic Violation)"; }
}
