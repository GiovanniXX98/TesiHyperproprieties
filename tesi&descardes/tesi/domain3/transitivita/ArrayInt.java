package it.univr.tesi.domain3.transitivita;
public class ArrayInt {
    public int val1;
    public int val2;
    public int compare(ArrayInt o1, ArrayInt o2) {
        if (o1.val1 == o2.val1) {
            if (o1.val2 == o2.val2) return 0;
            else {
                if (o1.val2 > o2.val2) return 1;
                else return -1;
            }
        } else {
            if (o1.val1 > o2.val1) return 1;
            else return -1;
        }
    }
}
