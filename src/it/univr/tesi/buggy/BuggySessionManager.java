package it.univr.tesi.buggy; 
import it.univr.tesi.domain.*; 
import it.univr.tesi.models.*;
public class BuggySessionManager implements Funzione {
    public static boolean isUnderMaintenance = false;
    public Object apply(Object input) {
        UserSession s = (UserSession) input;
        // BUG: Il risultato cambia se il sistema entra in manutenzione
        if (isUnderMaintenance) return 0L;
        return (long)s.userId.hashCode();
    }
    public String getName() { return "BuggySession (Consistent Violation)"; }
}
