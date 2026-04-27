package it.univr.tesi.domain;

public class SignedDocument extends Document {
    public final String signature;

    public SignedDocument(String c, String s) {
        super(c);
        this.signature = s;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null)
            return false;
        // Se non è un SignedDocument, delega alla superclasse (Document)
        // Questo garantisce simmetria con Document
        if (!(o instanceof SignedDocument))
            return super.equals(o);

        SignedDocument sd = (SignedDocument) o;
        return super.equals(o) && this.signature.equals(sd.signature);
    }
}
