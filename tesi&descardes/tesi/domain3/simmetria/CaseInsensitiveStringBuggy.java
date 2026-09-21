package it.univr.tesi.domain3.simmetria;
public class CaseInsensitiveStringBuggy {
    public int value;
    public int equals(CaseInsensitiveStringBuggy o1, CaseInsensitiveStringBuggy o2) {
        if (o1.value < 0) {
            if (o1.value == o2.value) return 1;
            if (o1.value == -o2.value) return 1;
            return 0;
        } else {
            if (o1.value == o2.value) return 1;
            return 0;
        }
    }
}
