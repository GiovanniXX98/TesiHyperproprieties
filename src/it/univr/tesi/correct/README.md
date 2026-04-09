# Casi Corretti - Correct Implementations

Questo documento descrive come le classi in questa cartella garantiscono il rispetto delle proprietà formali.

## 1. ConsistentSessionHasher (Consistenza/Determinismo)
*   **Strategia:** Utilizza esclusivamente campi immutabili dell'oggetto `UserSession` (`userId` e `startTime`).
*   **Risultato:** Non essendoci dipendenze da stati globali o variabili mutabili, l'output è garantito essere identico per ogni chiamata con lo stesso input.

## 2. SymmetricDocumentComparator (Simmetria)
*   **Strategia:** Prima di invocare `equals`, verifica che `a.getClass() == b.getClass()`.
*   **Risultato:** Questo controllo previene la disparità di comportamento tra classi base (`Document`) e sottoclassi (`SignedDocument`). Se le classi differiscono, la relazione è falsa in entrambe le direzioni; se sono uguali, viene usata l'implementazione di `equals` specifica di quella classe, garantendo simmetria.

## 3. CorrectShippingService (Monotonicità)
*   **Strategia:** Definisce una funzione lineare a tratti crescente.
    *   Sotto i 50kg: `peso * 10`.
    *   Sopra i 50kg: `500 + (peso - 50) * 15`.
*   **Risultato:** Al punto di giunzione (50kg), entrambi i rami valgono 500. La pendenza rimane positiva (da 10 a 15), garantendo che il costo non diminuisca mai all'aumentare del peso.

## 4. InjectiveOrderTracker (Iniettività)
*   **Strategia:** Concatena `storeCode` e `orderId` in una stringa univoca.
*   **Risultato:** Ogni combinazione distinta di negozio e ID ordine produce una stringa diversa. Poiché non vengono scartate informazioni discriminanti, la funzione è iniettiva.

## 5. StrictTaskScheduler (Asimmetria)
*   **Strategia:** Definisce un ordine totale stretto.
    1.  Gestisce le emergenze: un'emergenza vince sempre su una non-emergenza.
    2.  In caso di parità di stato "emergency", usa l'ID numerico (`tA.id < tB.id`).
*   **Risultato:** Se `A` ha priorità su `B`, è impossibile che `B` l'abbia su `A` (perché l'ID o lo stato di emergenza saranno necessariamente diversi o ordinati univocamente), garantendo l'asimmetria.
