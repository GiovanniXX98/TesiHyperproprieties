package it.univr.tesi.domain3.simmetria;

public class CaseInsensitiveStringBuggy {
    public int value;
    public int isCaseInsensitive;

    public int equals(CaseInsensitiveStringBuggy o1, CaseInsensitiveStringBuggy o2) {
        // Logica BUGGY asimmetrica: controllo SOLO il flag di o1!
        if (o1.isCaseInsensitive == 1) {
            if (o1.value == o2.value) return 1;
            if (o1.value == -o2.value) return 1;
            return 0;
        }
        
        // Altrimenti confronto esatto
        if (o1.value == o2.value) return 1;
        return 0;
    }
}
