package it.univr.tesi.correct;

import it.univr.tesi.domain.*;
import it.univr.tesi.models.*;

public class InjectiveOrderTracker implements Funzione {
    public Object apply(Object input) {
        EcommerceOrder o = (EcommerceOrder) input;
        // Combina tutti i campi per garantire iniettività
        return o.storeCode + "_" + o.orderId;
        // lo store order deve essere quindi una primary key altrimenti l'ordine
        // puo comunque risultare duplicato , e la funzione non deve essere salvata come
        // un semplice store e order id ma ci vuole un database dove metto come return
        // l'ogetto primary
        // key come ordine , in modo tale che non ci siano collisioni
        // non posso pensare solo di sommare i due numeri perche cio risulta errato
        // perche 1+99 e 99+1 fanno entrambi 100
        // necessario database

        // si potrebbe mettere questa come funzione buggy adirittura e associare alla
        // correct quella con database
    }

    public String getName() {
        return "InjectiveOrder (Injective)";
    }
}
