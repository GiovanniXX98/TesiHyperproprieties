package it.univr.tesi.correct; 
import it.univr.tesi.domain.*; 
import it.univr.tesi.models.*;
public class InjectiveOrderTracker implements Funzione {
    public Object apply(Object input) {
        EcommerceOrder o = (EcommerceOrder) input;
        // Combina tutti i campi per garantire iniettività
        return o.storeCode + "_" + o.orderId;
    }
    public String getName() { return "InjectiveOrder (Injective)"; }
}
