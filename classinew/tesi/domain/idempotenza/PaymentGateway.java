package it.univr.tesi.domain.idempotenza;

import java.util.HashMap;
import java.util.Map;

/**
 * Benchmark Idempotenza (2-Safety): PaymentGateway (Versione CORRETTA)
 * L'invocazione di un addebito con una chiave di idempotenza (idempotency key)
 * garantisce che ritrasmissioni o doppie chiamate non duplichino l'addebito.
 *
 * Proprietà di 2-Safety (Idempotenza di stato):
 * ⟨ stato₁ = stato₂ ⟩ charge(key, amount) ⟨ ret₁ = ret₂ ∧ balance₁' = balance₂' ⟩
 */
public class PaymentGateway {

    private double totalBalance;
    private final Map<String, Double> processedTransactions = new HashMap<>();

    public PaymentGateway(double initialBalance) {
        this.totalBalance = initialBalance;
    }

    public double getBalance() {
        return totalBalance;
    }

    public boolean charge(String idempotencyKey, double amount) {
        if (idempotencyKey == null || amount <= 0) return false;

        // Se la transazione è già stata registrata con questa chiave, è una no-op idempotente
        if (processedTransactions.containsKey(idempotencyKey)) {
            return true;
        }

        if (totalBalance >= amount) {
            totalBalance -= amount;
            processedTransactions.put(idempotencyKey, amount);
            return true;
        }
        return false;
    }
}
