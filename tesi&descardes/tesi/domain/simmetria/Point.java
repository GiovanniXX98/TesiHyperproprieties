package it.univr.tesi.domain.simmetria;

import java.util.Objects;

/**
 * Benchmark Simmetria (2-Safety): Point & ColorPoint
 * Ispirato al classico caso di studio di Joshua Bloch (Effective Java) e Descartes.
 *
 * Proprietà di 2-Safety (Simmetria):
 * ⟨ x₁ = y₂ ∧ y₁ = x₂ ⟩ equals(x, y) ⟨ ret₁ = ret₂ ⟩
 */
public class Point {
    public final int x;
    public final int y;

    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Point)) return false;
        Point point = (Point) o;
        return x == point.x && y == point.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "Point(" + x + ", " + y + ")";
    }
}
