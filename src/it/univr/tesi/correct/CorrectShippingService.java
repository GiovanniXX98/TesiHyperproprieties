package it.univr.tesi.correct;

import it.univr.tesi.domain.*;
import it.univr.tesi.models.*;

public class CorrectShippingService implements Funzione {
    public Object apply(Object input) {
        ShippingPackage p = (ShippingPackage) input;
        if (p.weight < 50)
            return (long) (p.weight * 10);
        return (long) (500 + (p.weight - 50) * 15); // Continuità e crescita
        // non rilevo nessun problema nel buggy rimangono identici se non sono nell
        // intorno del problema
        // se non vado ad analizzare la funzione in punti precisi
    }

    public String getName() {
        return "CorrectShipping (Monotonic)";
    }
}
