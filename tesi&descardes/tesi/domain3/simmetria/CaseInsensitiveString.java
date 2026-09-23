package it.univr.tesi.domain3.simmetria;

public class CaseInsensitiveString {
    public int value;
    public int isCaseInsensitive; // Usiamo int per non confondere Descartes

    public int equals(CaseInsensitiveString o1, CaseInsensitiveString o2) {
        // Se il primo è case-insensitive
        if (o1.isCaseInsensitive == 1) {
            if (o1.value == o2.value) return 1;
            if (o1.value == -o2.value) return 1;
            return 0;
        }
        
        // Se il secondo è case-insensitive
        if (o2.isCaseInsensitive == 1) {
            if (o1.value == o2.value) return 1;
            if (o1.value == -o2.value) return 1;
            return 0;
        }
        
        // Altrimenti confronto esatto
        if (o1.value == o2.value) return 1;
        return 0;
    }
}
