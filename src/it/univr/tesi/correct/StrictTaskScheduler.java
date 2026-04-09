package it.univr.tesi.correct; 
import it.univr.tesi.domain.*; 
import it.univr.tesi.models.*;
public class StrictTaskScheduler implements Relation {
    public boolean test(Object a, Object b) {
        Task tA = (Task) a;
        Task tB = (Task) b;
        // a  ogni if controllo entrambi i task e  valuto ogni possibilita o scenario 
        // con finalita di dire si A ha precedenza su B o no e A e  emergenza
        // se caso di entrambe vere confronto con id 
        if (tA.isEmergency && !tB.isEmergency) return true;
        if (!tA.isEmergency && tB.isEmergency) return false;
        return tA.id < tB.id; // Ordine totale stretto
    }
    public String getName() { return "StrictScheduler (Asymmetric)"; }
}
