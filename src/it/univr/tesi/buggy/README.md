
# Casi di Errore - Buggy Implementations

Questo documento descrive i motivi per cui le classi in questa cartella falliscono la verifica delle proprietà formali.

## 1. BuggySessionManager (Violazione di Consistenza/Determinismo)
*   **Proprietà:** Una funzione deve restituire lo stesso output per lo stesso input in ogni istante.
*   **Perché fallisce:** La classe utilizza uno stato mutabile globale `isUnderMaintenance`. Se il sistema entra in manutenzione tra due chiamate successive con lo stesso oggetto `UserSession`, il risultato passerà da un hash valido a `0L`, violando il determinismo.

## 2. BuggySymmetryDocs (Violazione di Simmetria)
*   **Proprietà:** Se `R(a, b)` è vero, allora `R(b, a)` deve essere vero.
*   **Perché fallisce:** Utilizza direttamente `a.equals(b)`. Poiché `Document.equals` usa `instanceof` e `SignedDocument.equals` pure, accade che:
    *   `document.equals(signedDocument)` è **VERO** (perché `SignedDocument` è istanza di `Document`).
    *   `signedDocument.equals(document)` è **FALSO** (perché `Document` non è istanza di `SignedDocument`).
    *   Questo rompe la simmetria della relazione.

## 3. BuggyShippingService (Violazione di Monotonicità)
*   **Proprietà:** All'aumentare dell'input (peso), l'output (costo) non deve diminuire.
*   **Perché fallisce:** Per pacchi sotto i 50kg, il costo è `peso * 10`. Per un pacco di 49.9kg, il costo è 499. Tuttavia, per pacchi >= 50kg, viene applicata una tariffa 450 piu il prezzo pertanto come se applicassi uno sconto.
    *   Un pacco più pesante (50kg) costa meno di uno più leggero (49.9kg), violando la crescita della funzione.

## 4. BuggyOrderHasher (Violazione di Iniettività)
*   **Proprietà:** Input diversi devono produrre output diversi.
*   **Perché fallisce:** La funzione ignora il campo `storeCode` dell'oggetto `EcommerceOrder` e restituisce solo `orderId`.
    *   Due ordini provenienti da negozi diversi (`storeA` e `storeB`) ma con lo stesso ID numerico produrranno lo stesso hash, causando una collisione che viola l'iniettività.

## 5. BuggyTaskPriority (Violazione di Asimmetria)
*   **Proprietà:** Se `A > B`, allora non può essere che `B > A`.
*   **Perché fallisce:** Se due task sono entrambi contrassegnati come `isEmergency`, la funzione restituisce `true` in entrambi i casi di confronto.
    *   `check(taskA, taskB)` restituisce `true`.
    *   `check(taskB, taskA)` restituisce `true`.
    *   In un sistema di priorità, questo crea un ciclo infinito dove entrambi hanno priorità sull'altro.
