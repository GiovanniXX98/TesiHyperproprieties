package it.univr.tesi.domain;
public class Document {
    public final String content;
    public Document(String c) { this.content = c; }
    @Override public boolean equals(Object o) {
        if (!(o instanceof Document)) return false;
        return ((Document)o).content.equals(this.content);
    }
}
