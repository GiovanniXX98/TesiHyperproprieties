package it.univr.tesi.domain.monotonia;

/**
 * Benchmark Monotonia (2-Safety): TaxBracket (Versione CORRETTA)
 * Calcolo dell'imposta progressiva a scaglioni marginali.
 *
 * Proprietà di 2-Safety (Monotonia del Reddito Netto):
 * ⟨ income₁ ≤ income₂ ⟩ computeNetIncome() ⟨ net₁ ≤ net₂ ⟩
 */
public class TaxBracket {

    public static double computeTax(double income) {
        if (income <= 0) return 0;
        double tax = 0;

        // Scaglione 1: fino a 10.000€ al 10%
        if (income <= 10000) {
            return income * 0.10;
        }
        tax += 10000 * 0.10;

        // Scaglione 2: da 10.000€ a 30.000€ al 20%
        if (income <= 30000) {
            return tax + (income - 10000) * 0.20;
        }
        tax += 20000 * 0.20;

        // Scaglione 3: oltre 30.000€ al 30%
        tax += (income - 30000) * 0.30;
        return tax;
    }

    public static double computeNetIncome(double income) {
        return income - computeTax(income);
    }
}
