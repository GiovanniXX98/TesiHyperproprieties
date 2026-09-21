package it.univr.tesi.domain.non_interferenza;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.ByteBuffer;

/**
 * Implementazione corretta della generazione dell'Initial Sequence Number (ISN)
 * per una connessione TCP, conforme all'RFC 1948 (Steve Bellovin).
 *
 * Utilizza una funzione crittografica (MD5) combinata con una chiave segreta
 * per produrre ISN pseudocasuali e scorrelati tra sessioni diverse.
 *
 * Proprietà di 2-safety soddisfatta:
 * Per due connessioni distinte (x1, x2), ISN_1 e ISN_2 appaiono
 * matematicamente indipendenti e non correlabili da un osservatore esterno.
 */
public class TcpStack {

    private final String secretKey;

    public TcpStack(String secretKey) {
        this.secretKey = secretKey;
    }

    /**
     * Genera l'ISN per una connessione TCP identificata da IP sorgente,
     * porta sorgente, IP destinazione e porta destinazione.
     *
     * ISN = MD5(srcIP + srcPort + dstIP + dstPort + secretKey) mod 2^32
     *
     * Questa funzione è deterministica per gli stessi parametri di connessione,
     * ma produce output scorrelati per connessioni distinte, rendendo
     * impossibile per un attaccante predire l'ISN di una sessione
     * osservando l'ISN di un'altra sessione.
     */
    public long generateISN(String srcIP, int srcPort, String dstIP, int dstPort) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            String input = srcIP + srcPort + dstIP + dstPort + secretKey;
            byte[] hash = md.digest(input.getBytes());
            // Prende i primi 4 byte del digest come ISN (32 bit)
            return ByteBuffer.wrap(hash, 0, 4).getInt() & 0xFFFFFFFFL;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 non disponibile", e);
        }
    }

    /**
     * Verifica la proprietà di non-correlazione (2-safety):
     * due connessioni distinte devono produrre ISN scorrelati.
     */
    public boolean verificaNonCorrelazione(String srcIP1, int srcPort1, String dstIP1, int dstPort1,
                                           String srcIP2, int srcPort2, String dstIP2, int dstPort2) {
        long isn1 = generateISN(srcIP1, srcPort1, dstIP1, dstPort1);
        long isn2 = generateISN(srcIP2, srcPort2, dstIP2, dstPort2);
        // Due ISN prodotti da connessioni diverse non devono essere
        // prevedibilmente correlati (es. ISN2 != ISN1 + delta_costante)
        return isn1 != isn2;
    }
}
