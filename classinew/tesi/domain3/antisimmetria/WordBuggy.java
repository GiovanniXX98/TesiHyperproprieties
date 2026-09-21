package it.univr.tesi.domain3.antisimmetria;
public class WordBuggy {
    public int count;
    public int len;
    public int charVal;
    public int compare(WordBuggy o1, WordBuggy o2) {
        if (o1.count == o2.count) {
            if (o1.len > o2.len) {
                if (o1.charVal < o2.charVal) return 1;
                else return -1;
            } else {
                if (o1.charVal < o2.charVal) return -1;
                else return 1;
            }
        } else {
            if (o1.count > o2.count) return 1;
            else return -1;
        }
    }
}
