package it.univr.tesi.domain.simmetria;

public class SignedDocumentbuggy extends Document {
    public final String signature;

    public SignedDocumentbuggy(String c, String s) {
        super(c);
        this.signature = s;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SignedDocumentbuggy))
            return false;
        return super.equals(o) && ((SignedDocumentbuggy) o).signature.equals(this.signature);
    }
}
