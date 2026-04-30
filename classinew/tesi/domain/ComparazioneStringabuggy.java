package it.univr.tesi.domain;

public class ComparazioneStringabuggy implements Comparable<ComparazioneStringabuggy> {
    public final String valore;

    public ComparazioneStringabuggy(String valore) {
        this.valore = valore;
    }

    @Override
    public int compareTo(ComparazioneStringabuggy other) {
        // CORRETTO: calcola la distanza esatta mantenendo l'informazione metrica
        return this.valore.length() - other.valore.length();
    }

    @Override
    public String toString() {
        return "StrBuggy(len=" + valore.length() + ")";
    }
}
