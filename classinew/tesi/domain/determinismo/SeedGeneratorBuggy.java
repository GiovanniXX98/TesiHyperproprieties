package it.univr.tesi.domain.determinismo;

import java.util.Random;

/**
 * Benchmark Determinismo (2-Safety): SeedGeneratorBuggy (Versione BUGGY)
 *
 * BUG: Inietta entropia casuale di sistema non controllata (es. nanosecondi di clock),
 * rendendo non deterministica e irriproducibile la sequenza anche a parità di seed iniziale.
 *
 * Violazione di Determinismo (2-Safety):
 * Due istanze avviate con seed₁ = seed₂ = 42L:
 * gen1.nextValue() != gen2.nextValue().
 */
public class SeedGeneratorBuggy {

    private final Random random;

    public SeedGeneratorBuggy(long seed) {
        // BUG: Inietta rumore temporale rompendo il determinismo del seed
        this.random = new Random(seed ^ System.nanoTime());
    }

    public int nextValue() {
        return random.nextInt(1000);
    }
}
