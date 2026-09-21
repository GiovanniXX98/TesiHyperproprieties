package it.univr.tesi.domain3.simmetria;
public class CaseInsensitiveString {
    public int value;
    public int equals(CaseInsensitiveString o1, CaseInsensitiveString o2) {
        if (o1.value == o2.value) return 1;
        if (o1.value == -o2.value) return 1;
        return 0;
    }
}
