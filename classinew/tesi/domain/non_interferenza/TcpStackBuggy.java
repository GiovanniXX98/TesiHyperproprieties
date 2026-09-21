package it.univr.tesi.domain.non_interferenza;

/**
 * Implementazione VULNERABILE della generazione dell'Initial Sequence Number (ISN)
 * per una connessione TCP, che replica il comportamento degli stack TCP/IP
 * delle prime implementazioni (pre-RFC 1948).
 *
 * L'ISN viene generato tramite un contatore globale incrementale,
 * rendendo il valore completamente predicibile da un attaccante esterno.
 *
 * Proprietà di 2-safety VIOLATA:
 * Per due connessioni distinte (x1, x2) avviate in sequenza,
 * ISN_2 = ISN_1 + INCREMENTO, permettendo a un attaccante di
 * predire l'ISN della vittima e lanciare un TCP Sequence Number
 * Prediction Attack (IP Spoofing).
 */
public class TcpStackBuggy {

    /**
     * Contatore globale che simula il timer incrementale fisso
     * delle prime implementazioni TCP/IP (es. 4.2BSD).
     * Il contatore cresce di un valore costante ad ogni nuova connessione.
     */
    private long globalCounter = 0;

    /**
     * Incremento costante per ogni nuova connessione.
     * Nelle implementazioni storiche, l'ISN veniva incrementato
     * di 128.000 ogni secondo e di 64.000 per ogni nuova connessione.
     */
    private static final long INCREMENT = 64000;

    /**
     * Genera l'ISN in modo DETERMINISTICO e PREDICIBILE.
     *
     * NOTA: i parametri srcIP, srcPort, dstIP, dstPort vengono
     * completamente IGNORATI. L'ISN dipende solo dal contatore globale.
     * Questo è esattamente il difetto sfruttato da Kevin Mitnick
     * nel celebre attacco del 1994 contro Tsutomu Shimomura.
     */
    public long generateISN(String srcIP, int srcPort, String dstIP, int dstPort) {
        globalCounter += INCREMENT;
        return globalCounter;
    }

    /**
     * Verifica la proprietà di non-correlazione (2-safety):
     * FALLISCE perché ISN_2 = ISN_1 + INCREMENT (correlazione lineare).
     */
    public boolean verificaNonCorrelazione(String srcIP1, int srcPort1, String dstIP1, int dstPort1,
                                           String srcIP2, int srcPort2, String dstIP2, int dstPort2) {
        long isn1 = generateISN(srcIP1, srcPort1, dstIP1, dstPort1);
        long isn2 = generateISN(srcIP2, srcPort2, dstIP2, dstPort2);
        // La differenza tra ISN consecutivi è SEMPRE uguale a INCREMENT
        // Un attaccante può predire ISN_2 conoscendo ISN_1
        return isn1 != isn2; // Restituisce true, ma la CORRELAZIONE è il vero problema
    }

    /**
     * Metodo che espone esplicitamente la vulnerabilità:
     * dato un ISN osservato, predice il prossimo ISN.
     */
    public long predictNextISN(long observedISN) {
        return observedISN + INCREMENT;
    }
}
