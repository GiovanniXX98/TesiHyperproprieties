package it.univr.tesi.domain.monotonia;

public class ComparazioneStringa implements Comparable<ComparazioneStringa> {
    public final String valore;

    public ComparazioneStringa(String valore) {
        this.valore = valore;
    }

    @Override
    public int compareTo(ComparazioneStringa other) {
        // CORRETTO: calcola la distanza esatta mantenendo l'informazione metrica
        return this.valore.length() - other.valore.length();
    }

    @Override
    public String toString() {
        return "StrBuggy(len=" + valore.length() + ")";
    }
}
