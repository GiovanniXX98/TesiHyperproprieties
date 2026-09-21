package it.univr.tesi.domain.idempotenza;

/**
 * Benchmark Idempotenza (2-Safety): ResourceCloserBuggy (Versione BUGGY)
 *
 * BUG: Lancia un'eccezione o altera contatori di riferimento al secondo
 * close().
 *
 * Violazione di Idempotenza:
 * Prima chiamata a close() -> successo (closed=true)
 * Seconda chiamata a close() -> lancia IllegalStateException invece di essere
 * una no-op.
 * una doppia chiamata da un sistema operativo per chiudere una risorsa non
 * causerebbero errori se l'operazione
 * fosse idempotente cosi genero un crash del sistema operativo se non viene
 * gestito.
 */
public class ResourceCloserBuggy implements AutoCloseable {

    private boolean closed = false;

    public boolean isClosed() {
        return closed;
    }

    @Override
    public void close() {
        // BUG: Non è idempotente, solleva errore se già chiuso
        if (closed) {
            throw new IllegalStateException("Resource already closed!");
        }
        closed = true;
    }
}
