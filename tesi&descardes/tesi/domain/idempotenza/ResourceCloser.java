package it.univr.tesi.domain.idempotenza;

/**
 * Benchmark Idempotenza (2-Safety): ResourceCloser (Versione CORRETTA)
 * Rispetta la specifica AutoCloseable: invocazioni successive di close() non
 * hanno effetto.
 * ad esmpio una doppia chiamata di un sistema operativo per chiudere una
 * risorsa non causa malfunzionamenti.
 */
public class ResourceCloser implements AutoCloseable {

    private boolean closed = false;
    private int closeCount = 0;

    public boolean isClosed() {
        return closed;
    }

    public int getCloseCount() {
        return closeCount;
    }

    @Override
    public void close() {
        // Idempotente: se già chiuso, non riesegue l'azione
        if (closed) {
            return;
        }
        closed = true;
        closeCount++;
    }
}
