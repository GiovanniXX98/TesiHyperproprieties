package it.univr.tesi.domain;
public class SignedDocument extends Document {
    public final String signature;
    public SignedDocument(String c, String s) { super(c); this.signature = s; }
    @Override public boolean equals(Object o) {
        if (!(o instanceof SignedDocument)) return false;
        return super.equals(o) && ((SignedDocument)o).signature.equals(this.signature);
    }
}
