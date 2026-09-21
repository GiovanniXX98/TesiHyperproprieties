package it.univr.tesi.domain.monotonia;

/**
 * Benchmark Monotonia (2-Safety): TaxBracketBuggy (Versione BUGGY)
 *
 * BUG: Invece di applicare aliquote marginali sui soli scaglioni incrementali,
 * applica l'aliquota piena sull'intero reddito lordo al superamento della soglia (cliff/scalino).
 *
 * Violazione di Monotonia (2-Safety):
 * Sia income₁ = 10.000€:
 *   tax₁ = 10.000 * 0.10 = 1.000€ => net₁ = 9.000€
 * Sia income₂ = 10.001€ (reddito lordo strettamente superiore, income₁ < income₂):
 *   tax₂ = 10.001 * 0.20 = 2.000,20€ => net₂ = 8.000,80€
 *
 * Nonostante income₁ ≤ income₂, abbiamo net₁ > net₂!
 * Il reddito netto decresce all'aumentare del lordo, violando la monotonia.
 */
public class TaxBracketBuggy {

    public static double computeTax(double income) {
        if (income <= 0) return 0;

        // BUG: Cliff effect (aliquota secca sull'intero montante)
        if (income <= 10000) {
            return income * 0.10;
        } else if (income <= 30000) {
            return income * 0.20; // Tassa TUTTO al 20%
        } else {
            return income * 0.30; // Tassa TUTTO al 30%
        }
    }

    public static double computeNetIncome(double income) {
        return income - computeTax(income);
    }
}
