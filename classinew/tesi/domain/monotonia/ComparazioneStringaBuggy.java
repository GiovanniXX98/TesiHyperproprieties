package it.univr.tesi.domain.monotonia;

public class ComparazioneStringaBuggy implements Comparable<ComparazioneStringaBuggy> {
    public final String valore;

    public ComparazioneStringaBuggy(String valore) {
        this.valore = valore;
    }

    @Override
    public int compareTo(ComparazioneStringaBuggy other) {
        // BUGGY: normalizza a 1, 0, -1 perdendo l'informazione metrica
        return Integer.compare(this.valore.length(), other.valore.length());
    }

    @Override
    public String toString() {
        return "Str(len=" + valore.length() + ")";
    }
}
