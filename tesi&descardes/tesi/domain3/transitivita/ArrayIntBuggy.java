package it.univr.tesi.domain3.transitivita;
public class ArrayIntBuggy {
    public int val1;
    public int val2;
    public int len;
    public int compare(ArrayIntBuggy o1, ArrayIntBuggy o2) {
        if (o1.len > o2.len) {
            if (o1.val1 > o2.val1) return 1;
            if (o1.val1 < o2.val1) return -1;
            return 0; // BUG: does not check val2 because min len is 1 (o2.len == 1)
        } else {
            if (o1.len < o2.len) {
                if (o1.val1 > o2.val1) return 1;
                if (o1.val1 < o2.val1) return -1;
                return 0;
            } else {
                if (o1.val1 > o2.val1) return 1;
                if (o1.val1 < o2.val1) return -1;
                if (o1.val2 > o2.val2) return 1;
                if (o1.val2 < o2.val2) return -1;
                return 0;
            }
        }
    }
}
