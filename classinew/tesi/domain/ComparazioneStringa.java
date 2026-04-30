package it.univr.tesi.domain;

public class ComparazioneStringa implements Comparable<ComparazioneStringa> {
    public final String valore;

    public ComparazioneStringa(String valore) {
        this.valore = valore;
    }

    @Override
    public int compareTo(ComparazioneStringa other) {
        // BUGGY: normalizza a 1, 0, -1 perdendo l'informazione metrica
        return Integer.compare(this.valore.length(), other.valore.length());
    }

    @Override
    public String toString() {
        return "Str(len=" + valore.length() + ")";
    }
}
