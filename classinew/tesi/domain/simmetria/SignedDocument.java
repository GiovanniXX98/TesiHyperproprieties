package it.univr.tesi.domain.simmetria;

public class SignedDocument extends Document {
    public final String signature;

    public SignedDocument(String c, String s) {
        super(c);
        this.signature = s;
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof SignedDocument) {
            SignedDocument sd = (SignedDocument) o;
            return this.signature.equals(sd.signature) && this.content.equals(sd.content);
        } else if (o instanceof Document) {
            Document d = (Document) o;
            return this.content.equals(d.content);
        } else {
            return false;
        }
    }
}
