package it.univr.tesi.correct;

import it.univr.tesi.domain.*;
import it.univr.tesi.models.*;

//usando hashcode vado a  risolvere ma potrei avere duplicati alla lunga ?
public class ConsistentSessionHasher implements Funzione {
    public Object apply(Object input) {
        UserSession s = (UserSession) input;
        return s.userId.hashCode() ^ Long.hashCode(s.startTime);
        // problema principale che la hash code risulta consistente fino a un certo
        // limite
    }

    public String getName() {
        return "ConsistentSession (Consistent)";
    }
}
