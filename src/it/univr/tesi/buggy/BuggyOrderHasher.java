package it.univr.tesi.buggy; 
import it.univr.tesi.domain.*;
import it.univr.tesi.models.*;
public class BuggyOrderHasher implements Funzione {
    public Object apply(Object input) {
        EcommerceOrder o = (EcommerceOrder) input;
        // BUG: Ignora lo storeCode. Ordini con lo stesso ID in store diversi collidono.
        return (long)o.orderId;
    }
    public String getName() { return "BuggyOrder (Injective Violation)"; }
}
