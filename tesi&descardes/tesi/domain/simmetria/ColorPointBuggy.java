package it.univr.tesi.domain.simmetria;

import java.util.Objects;

/**
 * Benchmark Simmetria (2-Safety): ColorPointBuggy
 *
 * BUG: Estende Point aggiungendo un campo 'color'.
 * In equals, tenta di confrontarsi con Point ignorando il colore solo se l'argomento è Point:
 * Se abbiamo p = Point(1, 2) e cp = ColorPointBuggy(1, 2, "RED"):
 * - p.equals(cp): Point confronta solo x e y tramite instanceof -> ritorna TRUE.
 * - cp.equals(p): ColorPointBuggy richiede che l'oggetto sia un ColorPointBuggy -> ritorna FALSE.
 * Violazione di simmetria: p.equals(cp) != cp.equals(p).
 */
public class ColorPointBuggy extends Point {
    public final String color;

    public ColorPointBuggy(int x, int y, String color) {
        super(x, y);
        this.color = (color == null) ? "" : color;
    }

    @Override
    public boolean equals(Object o) {
        // BUG: se o non è ColorPointBuggy, rifiuta il confronto anche se o.equals(this) accetta ColorPointBuggy!
        if (!(o instanceof ColorPointBuggy)) {
            return false;
        }
        ColorPointBuggy cp = (ColorPointBuggy) o;
        return super.x == cp.x && super.y == cp.y && this.color.equals(cp.color);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.x, super.y, color);
    }

    @Override
    public String toString() {
        return "ColorPointBuggy(" + x + ", " + y + ", color=" + color + ")";
    }
}
