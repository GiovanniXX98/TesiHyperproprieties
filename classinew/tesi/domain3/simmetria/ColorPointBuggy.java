package it.univr.tesi.domain3.simmetria;
public class ColorPointBuggy {
    public int x;
    public int isColorPoint;
    public int color;
    public int equals(ColorPointBuggy o1, ColorPointBuggy o2) {
        if (o1.isColorPoint == 0) {
            if (o1.x == o2.x) return 1; else return 0;
        } else {
            if (o2.isColorPoint == 0) return 0;
            else {
                if (o1.x == o2.x) {
                    if (o1.color == o2.color) return 1;
                }
                return 0;
            }
        }
    }
}
