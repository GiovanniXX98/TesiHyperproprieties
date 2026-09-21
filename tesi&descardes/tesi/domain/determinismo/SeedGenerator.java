package it.univr.tesi.domain.determinismo;

import java.util.Random;

/**
 * Benchmark Determinismo (2-Safety): SeedGenerator (Versione CORRETTA)
 * Data la stessa chiave / seed iniziale, produce sequenze numeriche identiche e riproducibili.
 *
 * Specifica CHL (2-Safety / Determinismo):
 * ⟨ seed₁ = seed₂ ⟩ nextValue() ⟨ out₁ = out₂ ⟩
 */
public class SeedGenerator {

    private final Random random;

    public SeedGenerator(long seed) {
        this.random = new Random(seed);
    }

    public int nextValue() {
        return random.nextInt(1000);
    }
}
