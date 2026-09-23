package it.univr.tesi.domain.simmetria;

import java.util.Objects;

/**
 * Benchmark Simmetria (2-Safety): ColorPoint (Versione Corretta)
 * Risolve il difetto di simmetria usando composizione invece dell'ereditarietà (consiglio di Joshua Bloch).
 */
public class ColorPoint {
    public final Point point;
    public final String color;

    public ColorPoint(int x, int y, String color) {
        this.point = new Point(x, y);
        this.color = (color == null) ? "" : color;
    }

    public Point asPoint() {
        return point;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ColorPoint cp = (ColorPoint) o;
        return point.equals(cp.point) && color.equals(cp.color);
    }

    @Override
    public int hashCode() {
        return Objects.hash(point, color);
    }

    @Override
    public String toString() {
        return "ColorPoint(" + point.x + ", " + point.y + ", color=" + color + ")";
    }
}
