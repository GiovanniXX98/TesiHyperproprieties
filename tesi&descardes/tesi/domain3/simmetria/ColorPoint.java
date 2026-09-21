package it.univr.tesi.domain3.simmetria;
public class ColorPoint {
    public int x;
    public int isColorPoint;
    public int color;
    public int equals(ColorPoint o1, ColorPoint o2) {
        if (o1.isColorPoint == o2.isColorPoint) {
            if (o1.isColorPoint == 0) {
                if (o1.x == o2.x) return 1; else return 0;
            } else {
                if (o1.x == o2.x) {
                    if (o1.color == o2.color) return 1;
                }
                return 0;
            }
        } else {
            if (o1.x == o2.x) return 1; else return 0;
        }
    }
}
