package it.univr.tesi.domain.idempotenza;

/**
 * Benchmark Idempotenza (2-Safety): PaymentGatewayBuggy (Versione BUGGY)
 *
 * BUG: Ignora la chiave di idempotenza e applica la detrazione del saldo ad
 * ogni chiamata.
 *
 * Violazione di Idempotenza (2-Safety):
 * Sia balance iniziale = 100€ e amount = 30€:
 * Chiamata 1 charge("TX_101", 30€) -> saldo = 70€
 * Chiamata 2 charge("TX_101", 30€) (es. timeout o retry di rete con STESSA
 * chiave) -> saldo = 40€!
 *
 * Lo stato dopo due chiamate consecutive con gli stessi parametri differisce
 * dallo stato dopo una singola chiamata: f(f(s)) != f(s).
 * Se ad esempio avessimo una chiamata http che prevede determinati rtt in
 * ingresso
 * e non riceviamo la risposta entro il timeout, la retry verra eseguita più
 * tardi.
 * Eseguire due volte la charge vorrebbe dire detrarre due volte l'importo dato
 * che
 * non controlliamo che la transazione sia già stata eseguita.
 */
public class PaymentGatewayBuggy {

    private double totalBalance;

    public PaymentGatewayBuggy(double initialBalance) {
        this.totalBalance = initialBalance;
    }

    public double getBalance() {
        return totalBalance;
    }

    public boolean charge(String idempotencyKey, double amount) {
        if (idempotencyKey == null || amount <= 0)
            return false;

        // BUG: Manca il controllo sul registro delle transazioni già eseguite!
        if (totalBalance >= amount) {
            totalBalance -= amount; // Addebito ripetuto duplicato
            return true;
        }
        return false;
    }
}
